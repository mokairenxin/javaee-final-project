package cn.campus.kit.service.impl;

import cn.campus.kit.common.BizException;
import cn.campus.kit.entity.LoanStatus;
import cn.campus.kit.mapper.*;
import cn.campus.kit.security.CurrentUser;
import cn.campus.kit.service.FileService;
import cn.campus.kit.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** 图片可由浏览器直接加载；借用凭证必须使用已登录的下载接口。 */
@Service
public class FileServiceImpl implements FileService {
    private final UserMapper users;
    private final EquipmentMapper items;
    private final LoanMapper loans;
    private final AttachmentMapper attachments;
    private final FileStore store;

    @Autowired
    public FileServiceImpl(UserMapper users, EquipmentMapper items, LoanMapper loans,
                           AttachmentMapper attachments, FileStore store) {
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.attachments = attachments;
        this.store = store;
    }

    @Transactional
    public UserVO avatar(MultipartFile file) {
        long id = CurrentUser.id();
        String next = store.save(file, true, 2);
        store.retireImage(users.lockAvatar(id));
        users.updateAvatar(id, FileStore.PUBLIC + next);
        return UserVO.of(users.find(id));
    }

    @Transactional
    public EquipmentVO cover(long id, MultipartFile file) {
        var next = store.save(file, true, 5);
        var item = items.lock(id);
        if (item == null) throw new BizException(404, "器材不存在");
        store.retireImage(item.coverUrl);
        items.updateCover(id, FileStore.PUBLIC + next);
        return items.find(id);
    }

    @Transactional
    public void attach(long loanId, MultipartFile[] files) {
        var loan = loans.lockLoan(loanId);
        if (loan == null) throw new BizException(404, "借单不存在");
        if (loan.userId != CurrentUser.id()) throw new BizException(403, "只能给自己的借单上传凭证");
        if (loan.status != LoanStatus.PENDING && loan.status != LoanStatus.BORROWED) {
            throw new BizException(409, "当前状态不能添加附件");
        }
        if (files.length == 0 || attachments.keys(loanId).size() + files.length > 5) {
            throw new BizException(400, "每张借单最多5个附件");
        }
        for (var file : files) {
            String key = store.save(file, false, 5);
            attachments.insert(loanId, FileStore.name(file), key);
        }
    }

    public Download download(long id) {
        var attachment = attachments.find(id);
        if (attachment == null) throw new BizException(404, "附件不存在");
        if (!CurrentUser.admin() && attachment.userId() != CurrentUser.id()) {
            throw new BizException(403, "没有该附件的下载权限");
        }
        return store.open(attachment.storageKey(), attachment.name(), false);
    }

    public Download image(String key) { return store.open(key, key, true); }

    public void scheduleCleanup(long loanId) {
        attachments.keys(loanId).forEach(store::retireAttachment);
    }
}
