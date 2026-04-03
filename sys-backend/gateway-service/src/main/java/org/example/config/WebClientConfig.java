package org.example.config;

import org.springframework.cloud.client.loadbalancer.reactive.LoadBalancedExchangeFilterFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * WebClient 配置类
 * 配置支持服务发现的 WebClient
 */
@Configuration
public class WebClientConfig {

    /**
     * 配置支持负载均衡的 WebClient.Builder
     * @param lbFunction 负载均衡过滤器
     * @return WebClient.Builder
     */
    @Bean
    public WebClient.Builder webClientBuilder(LoadBalancedExchangeFilterFunction lbFunction) {
        return WebClient.builder()
                .filter(lbFunction);
    }
}