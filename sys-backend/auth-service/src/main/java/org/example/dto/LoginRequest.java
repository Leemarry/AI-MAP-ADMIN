package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求 DTO
 * 
 * 功能说明：
 * - 封装用户登录时的请求参数
 * - 包含用户名和密码两个必填字段
 * - 使用 Jakarta Validation 进行参数校验
 * 
 * 使用场景：
 * - 用户登录接口的请求体
 */
@Data
public class LoginRequest {
    
    /**
     * 用户名（登录账号）
     * 必填字段，不能为空
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     * 必填字段，不能为空
     * 注意：实际存储时会进行 MD5 加密
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}
