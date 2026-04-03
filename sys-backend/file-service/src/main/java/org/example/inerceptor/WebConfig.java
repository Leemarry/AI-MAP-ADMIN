package org.example.inerceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截所有接口，走内部鉴权
        registry.addInterceptor(new InnerRequestInterceptor())
                .addPathPatterns("/**")         // 拦截所有接口
                .excludePathPatterns("/login");  // ✅ 排除登录接口，不校验
    }
}
