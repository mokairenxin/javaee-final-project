package cn.campus.kit.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 限制内容嗅探，访问日志不记录令牌、查询参数或请求正文。 */
public class RequestFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(RequestFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        var request = (HttpServletRequest) req;
        var response = (HttpServletResponse) res;
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-store");
        long start = System.nanoTime();
        try {
            chain.doFilter(req, res);
        } finally {
            log.debug("{} {} {} ({} ms)", request.getMethod(), request.getRequestURI(),
                response.getStatus(), (System.nanoTime() - start) / 1_000_000);
        }
    }
}
