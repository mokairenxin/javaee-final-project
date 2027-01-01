package cn.campus.kit.service.impl;

import cn.campus.kit.common.*;
import cn.campus.kit.dto.Account;
import cn.campus.kit.entity.User;
import cn.campus.kit.mapper.UserMapper;
import cn.campus.kit.security.*;
import cn.campus.kit.service.UserService;
import cn.campus.kit.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 只允许注册为学生；数据库唯一索引兜底并发注册。 */
@Service
public class UserServiceImpl implements UserService {
    private final UserMapper users;
    private final JwtTokens tokens;
    private final BCryptPasswordEncoder encoder;

    @Autowired
    public UserServiceImpl(UserMapper users, JwtTokens tokens, BCryptPasswordEncoder encoder) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
    }

    @Transactional
    public UserVO register(Account.Register form) {
        if (users.findByUsername(form.username()) != null) throw new BizException(409, "用户名已被注册");
        users.insert(form.username(), form.name().strip(), encoder.encode(form.password()));
        return UserVO.of(users.findByUsername(form.username()));
    }

    public LoginVO login(Account.Login form) {
        User user = users.findByUsername(form.username());
        if (user == null || !encoder.matches(form.password(), user.password())) {
            throw new BizException(401, "用户名或密码不正确");
        }
        if (!user.enabled()) throw new BizException(403, "账号已停用");
        return new LoginVO(tokens.issue(user), UserVO.of(user));
    }

    /** 每次请求复核角色和凭证版本，注销和禁用均立即生效。 */
    public UserVO identify(String header) {
        var identity = tokens.parse(header);
        User user = users.find(identity.id());
        if (user == null || !user.enabled() || user.tokenVersion() != identity.version()) {
            throw new BizException(401, "本次登录已失效");
        }
        return UserVO.of(user);
    }

    public void logout() { users.revoke(CurrentUser.id()); }

    @Transactional
    public UserVO rename(String name) {
        users.rename(CurrentUser.id(), name.strip());
        return UserVO.of(users.find(CurrentUser.id()));
    }

    public PageResult<UserVO> list(int page, int size, String keyword, String order) {
        return PageResult.query(page, size, () -> users.list(keyword, order));
    }

    public void setEnabled(long id, boolean enabled) {
        if (users.setEnabled(id, enabled) == 0) throw new BizException(409, "只能管理现有学生账号");
    }
}
