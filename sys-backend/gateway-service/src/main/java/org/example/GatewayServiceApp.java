package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 网关服务启动类
 * 
 * 功能说明：
 * - 作为所有微服务的统一入口
 * - 路由转发到各个微服务
 * - 集成 Nacos 服务发现
 * - 集成 Sentinel 流量控制
 * - 跨域处理
 * - 统一鉴权（通过 AuthFilter）
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class GatewayServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApp.class, args);
    }
}
