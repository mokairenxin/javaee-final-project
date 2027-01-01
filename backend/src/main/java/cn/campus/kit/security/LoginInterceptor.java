package cn.campus.kit.security;

import cn.campus.kit.common.BizException;
import cn.campus.kit.service.UserService;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    private final UserService users;
    public LoginInterceptor(UserService users) { this.users = users; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) return true;
        var person = users.identify(request.getHeader("Authorization"));
        if (handler instanceof HandlerMethod method && person.role() != 1
            && (method.hasMethodAnnotation(AdminOnly.class) || method.getBeanType().isAnnotationPresent(AdminOnly.class))) {
            throw new BizException(403, "需要管理员权限");
        }
        request.setAttribute(CurrentUser.ATTRIBUTE, person);
        return true;
    }
}
