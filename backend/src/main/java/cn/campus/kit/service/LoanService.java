package cn.campus.kit.service;

import cn.campus.kit.common.PageResult;
import cn.campus.kit.dto.LoanAction;
import cn.campus.kit.dto.LoanQuery;
import cn.campus.kit.dto.LoanRequest;
import cn.campus.kit.vo.LoanVO;

import java.io.IOException;

/** 管理借用申请、库存交接及借还历史。 */
public interface LoanService {
    PageResult<LoanVO> list(LoanQuery query, int pageNum, int pageSize);
    byte[] export(LoanQuery query) throws IOException;
    LoanVO create(LoanRequest request);
    LoanVO edit(long id, LoanRequest request);
    void delete(long id);
    LoanVO act(long id, LoanAction action, String remark);
}
