package cn.campus.kit.service;

import cn.campus.kit.common.PageResult;
import cn.campus.kit.dto.Account;
import cn.campus.kit.vo.*;

public interface UserService {
    UserVO register(Account.Register input);
    LoginVO login(Account.Login input);
    UserVO identify(String authorization);
    void logout();
    UserVO rename(String name);
    PageResult<UserVO> list(int pageNum, int pageSize, String keyword, String order);
    void setEnabled(long id, boolean enabled);
}
