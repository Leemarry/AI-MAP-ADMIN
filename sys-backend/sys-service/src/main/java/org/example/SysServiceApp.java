package org.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@MapperScan("org.example.mapper")
@RefreshScope // 配置自动刷新
@EnableFeignClients // 启用 Feign 客户端
public class SysServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(SysServiceApp.class, args);
    }
}
