package cn.campus.kit.service.impl;

import cn.campus.kit.common.BizException;
import cn.campus.kit.common.PageResult;
import cn.campus.kit.dto.LoanAction;
import cn.campus.kit.dto.LoanQuery;
import cn.campus.kit.dto.LoanRequest;
import cn.campus.kit.entity.Loan;
import cn.campus.kit.entity.LoanStatus;
import cn.campus.kit.mapper.LoanMapper;
import cn.campus.kit.security.CurrentUser;
import cn.campus.kit.service.FileService;
import cn.campus.kit.service.LoanService;
import cn.campus.kit.vo.LoanVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;

/** 申请不占库存。管理员交付器材时扣减，验收实物后才归还库存。 */
@Service
public class LoanServiceImpl implements LoanService {
    private static final Logger log = LoggerFactory.getLogger(LoanServiceImpl.class);
    private static final int EXPORT_LIMIT = 5000;
    private final LoanMapper loans;
    private final FileService files;

    @Autowired
    public LoanServiceImpl(LoanMapper loans, FileService files) {
        this.loans = loans;
        this.files = files;
    }

    private Long ownerFilter() {
        return CurrentUser.admin() ? null : CurrentUser.id();
    }

    /** 与导出、附件下载保持一致的可见范围，普通用户只可读取自己的申请。 */
    @Override
    @Transactional(readOnly = true)
    public PageResult<LoanVO> list(LoanQuery query, int pageNum, int pageSize) {
        if (pageNum < 1 || pageNum > 1_000_000 || pageSize < 1 || pageSize > 100) {
            throw new BizException(400, "页码或每页数量超出范围");
        }
        Long owner = ownerFilter();
        long total = loans.count(owner, query);
        long offset = (long) (pageNum - 1) * pageSize;
        return new PageResult<>(loans.search(owner, query, offset, pageSize), total, pageNum, pageSize);
    }

    /** 限制单次导出规模，超限提示先筛选，不静默截断数据。 */
    @Override
    public byte[] export(LoanQuery query) throws IOException {
        var rows = loans.search(ownerFilter(), query, 0, EXPORT_LIMIT + 1);
        if (rows.size() > EXPORT_LIMIT) {
            throw new BizException(400, "单次最多导出 5000 条借用记录，请缩小筛选范围");
        }
        return LoanWorkbook.create(rows);
    }

    @Override
    @Transactional
    public LoanVO create(LoanRequest request) {
        if (CurrentUser.admin()) {
            throw new BizException(403, "请使用学生账号提交借用申请");
        }
        Loan loan = new Loan();
        loan.userId = CurrentUser.id();
        fillApplication(loan, request);
        loans.insert(loan);
        return loans.detail(loan.id);
    }

    @Override
    @Transactional
    public LoanVO edit(long id, LoanRequest request) {
        Loan loan = lockForAction(id, false, LoanStatus.PENDING);
        fillApplication(loan, request);
        loans.edit(loan);
        return loans.detail(id);
    }

    @Override
    @Transactional
    public void delete(long id) {
        lockForAction(id, false, LoanStatus.PENDING);
        // 数据库外键级联清理附件记录。物理文件只在事务提交后删除。
        files.scheduleCleanup(id);
        if (loans.deletePending(id) != 1) {
            throw new BizException(409, "申请状态已变化，请刷新");
        }
    }

    private void fillApplication(Loan loan, LoanRequest request) {
        var today = LocalDate.now();
        if (!request.dueDate().isAfter(today) || request.dueDate().isAfter(today.plusDays(90))) {
            throw new BizException(400, "归还日期应在未来 1 至 90 天内");
        }
        Integer available = loans.lockAvailable(request.equipmentId());
        if (available == null) {
            throw new BizException(404, "器材不存在");
        }
        if (available < request.quantity()) {
            throw new BizException(409, "可借数量不足，请调整借用数量");
        }
        loan.equipmentId = request.equipmentId();
        loan.quantity = request.quantity();
        loan.dueDate = request.dueDate();
        loan.purpose = request.purpose().strip();
    }

    /** 锁定借用单后再判断原状态，防止审批、撤销、编辑、验收并发执行。 */
    private Loan lockForAction(long id, boolean adminRequired, LoanStatus expected) {
        if (CurrentUser.admin() != adminRequired) {
            throw new BizException(403, "当前角色无权执行此操作");
        }
        Loan loan = loans.lockLoan(id);
        if (loan == null) {
            throw new BizException(404, "借用单不存在");
        }
        if (!adminRequired && loan.userId != CurrentUser.id()) {
            throw new BizException(403, "只能操作自己的借用单");
        }
        if (loan.status != expected) {
            throw new BizException(409, "借用单当前状态为“" + loan.status.label() + "”，请刷新");
        }
        return loan;
    }

    /** 同一借用单只能成功交接一次；任一步失败，状态和库存同时回滚。 */
    @Override
    @Transactional
    public LoanVO act(long id, LoanAction action, String remark) {
        Loan loan = lockForAction(id, action.admin, action.from);
        switch (action) {
            case REJECT -> {
                if (remark.isBlank()) {
                    throw new BizException(400, "拒绝申请时请填写原因");
                }
            }
            case APPROVE -> {
                if (!loan.dueDate.isAfter(LocalDate.now())) {
                    throw new BizException(409, "预计归还日期已到，请让申请人修改日期后重新审批");
                }
                if (loans.takeStock(loan) != 1) {
                    throw new BizException(409, "剩余库存不足，无法出借");
                }
            }
            case CONFIRM_RETURN -> {
                if (loans.restoreStock(loan) != 1) {
                    throw new BizException(409, "归还后将超过库存总量，请检查器材档案");
                }
            }
            case CANCEL, REQUEST_RETURN -> {
                // 用户申请归还时实物仍在借用中，由管理员验收后恢复库存。
            }
        }
        if (loans.transition(id, action.from, action.to, remark) != 1) {
            throw new BizException(409, "借用单状态已变化，请刷新");
        }
        log.info("借用单 {} 由用户 {} 执行 {}", id, CurrentUser.id(), action);
        return loans.detail(id);
    }
}
