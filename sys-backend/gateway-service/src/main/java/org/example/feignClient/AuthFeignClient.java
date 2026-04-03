package org.example.feignClient;

import org.example.common.Result;
import org.example.vo.VerifyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service", path = "/sso")
public interface AuthFeignClient {

    @PostMapping("/auth/verify")
    Result<VerifyResponse> verify(@RequestHeader("Authorization") String authHeader);
}
