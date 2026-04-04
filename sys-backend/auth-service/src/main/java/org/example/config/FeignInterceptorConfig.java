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
                // 始终添加内部服务调用标识，确保即使没有 HTTP 请求上下文也能通过拦截器
                template.header("X-Internal-Service", "true");

                // 如果有 HTTP 请求上下文，再传递用户信息
                RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
                    String username = request.getHeader("X-Username");
                    String userId = request.getHeader("X-User-Id");
                    if (username != null) {
                        template.header("X-Username", username);
                    }
                    if (userId != null) {
                        template.header("X-User-Id", userId);
                    }
                }
            }
        };
    }
}