package org.example.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Feign 拦截器配置
 * 
 * 功能说明：
 * - 为所有 Feign 远程调用添加必要的请求头
 * - 确保微服务内部调用能够通过安全拦截器
 * - 传递当前用户上下文信息
 * 
 * 关键特性：
 * - 始终添加 X-Internal-Service: true 标识内部调用
 * - 在有 HTTP 请求上下文时传递 X-Username 和 X-User-Id
 * - 即使没有请求上下文也能正常工作（如定时任务、异步调用等）
 */
@Configuration
public class FeignInterceptorConfig {

    /**
     * Feign 全局拦截器 Bean
     * 
     * 功能说明：
     * - 每次 Feign 远程调用都会执行此拦截器
     * - 配置内部调用标识和用户信息传递
     * 
     * @return RequestInterceptor 拦截器实例
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 始终添加内部服务调用标识，确保即使没有 HTTP 请求上下文也能通过拦截器
                // 这是最重要的标识，file-service 的拦截器会检查这个头
                template.header("X-Internal-Service", "true");

                // 如果有 HTTP 请求上下文，再传递用户信息
                // 这样可以在目标服务中获取当前操作的用户信息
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