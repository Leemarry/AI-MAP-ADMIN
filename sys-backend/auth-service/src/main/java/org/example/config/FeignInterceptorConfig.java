package org.example.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.example.vo.UserContext;
import org.example.vo.VerifyResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class FeignInterceptorConfig {

    // Feign 全局拦截器 —— 每次调用都会执行
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // ====================== 你想塞什么，这里写 ======================

                // 1. 获取当前请求的 request
                RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
                if (attributes == null) return;
                HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();

                // 2. 往 Feign 请求头里塞东西（示例：username、userId、自定义头）
                String username = request.getHeader("X-Username");
                String userId = request.getHeader("X-User-Id");

                template.header("X-Username", username);
                template.header("X-User-Id", userId);
                template.header("X-Internal-Service", "true"); // 自定义头

                // =================================================================
            }
        };
    }
}