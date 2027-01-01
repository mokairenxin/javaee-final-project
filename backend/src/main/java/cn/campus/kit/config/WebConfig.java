package cn.campus.kit.config;

import cn.campus.kit.security.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final LoginInterceptor interceptor;
    private final String[] origins;

    public WebConfig(LoginInterceptor interceptor, @Value("${kit.origins}") String[] origins) {
        this.interceptor = interceptor;
        this.origins = origins;
    }

    @Bean
    public static BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<RequestFilter> requestFilter() {
        return new FilterRegistrationBean<>(new RequestFilter());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/**")
            .excludePathPatterns("/api/auth/login", "/api/auth/register", "/api/images/*");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins(origins)
            .allowedHeaders("Authorization", "Content-Type").exposedHeaders("Content-Disposition")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS").maxAge(3600);
    }
}
