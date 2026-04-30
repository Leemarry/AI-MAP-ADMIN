package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 创建用户请求 DTO
 * 
 * 功能说明：
 * - 封装创建新用户的请求参数
 * - 密码会自动使用 MD5 + salt 加密存储
 * 
 * 字段说明：
 * - username: 用户名（必填，唯一）
 * - password: 密码（必填，明文传输）
 * - nickname: 昵称
 * - email: 邮箱
 * - phone: 手机号
 * - gender: 性别（0-未知，1-男，2-女）
 * - userType: 用户类型（1-管理员，2-普通用户，默认2）
 * - avatar: 头像文件 ID（可选）
 */
@Data
public class UserCreateRequest {
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Integer userType;
    private Long avatar;
    /** 所属公司ID */
    private Long companyId;
    /** 角色ID列表 */
    private List<Long> roleIds;
}
