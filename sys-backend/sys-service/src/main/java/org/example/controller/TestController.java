package org.example.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope // 配置自动刷新
@RequestMapping("/test")
public class TestController {

    @Value("${config.info}")
    private String configInfo;

    @GetMapping("/hello")
    public String hello() {
        return "hello world2";
    }

    @GetMapping("/config")
    public String config() {
        return configInfo;
    }
}
