package cn.campus.kit;

import com.github.pagehelper.PageInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** 校园器材借还服务，接口统一位于 /api。 */
@SpringBootApplication
@MapperScan("cn.campus.kit.mapper")
public class KitApplication {
    public static void main(String[] args) {
        SpringApplication.run(KitApplication.class, args);
    }

    @Bean
    public PageInterceptor pageInterceptor() {
        return new PageInterceptor();
    }
}
