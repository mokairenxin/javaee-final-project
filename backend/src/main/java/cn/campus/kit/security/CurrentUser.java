package cn.campus.kit.security;

import cn.campus.kit.common.BizException;
import cn.campus.kit.vo.UserVO;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/** 身份跟随当前 HTTP 请求，不从前端提交的用户编号推断。 */
public final class CurrentUser {
    static final String ATTRIBUTE = "kit.identity";
    private CurrentUser() {}

    public static UserVO get() {
        Object user = RequestContextHolder.currentRequestAttributes()
            .getAttribute(ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        if (user instanceof UserVO account) return account;
        throw new BizException(401, "请先登录");
    }

    public static long id() { return get().id(); }
    public static boolean admin() { return get().role() == 1; }
}
