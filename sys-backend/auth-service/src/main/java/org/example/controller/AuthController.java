package org.example.controller;

import org.example.common.Result;
import org.example.dto.LoginRequest;
import org.example.service.AuthService;
import org.example.utils.LogUtils;
import org.example.vo.LoginResponse;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String LOGIN_URL = "http://localhost:8025/#/login";  // 单点登录 URL

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public Result<VerifyResponse> verify(@RequestHeader("Authorization") String authHeader) {
        LogUtils.info(AuthController.class, "Authorization: " + authHeader);
        String token = authHeader.replace("Bearer ", "");
        VerifyResponse response = authService.verify(token);
        return Result.success(response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return Result.success();
    }

    @GetMapping("/user-id")
    public Result<Long> getUserId(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = authService.getUserIdByToken(token);
        if (userId == null) {
            return Result.error("Token 无效");
        }
        return Result.success(userId);
    }
}
