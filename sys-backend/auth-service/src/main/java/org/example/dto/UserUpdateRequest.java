package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 更新用户请求 DTO
 * 
 * 功能说明：
 * - 封装更新用户信息的请求参数
 * - 所有字段都是可选的，只更新传入的字段
 * 
 * 字段说明：
 * - nickname: 昵称
 * - email: 邮箱
 * - phone: 手机号
 * - gender: 性别（0-未知，1-男，2-女）
 * - userType: 用户类型（1-管理员，2-普通用户）
 * - status: 状态（1-正常，0-禁用）
 * - avatar: 头像文件 ID
 */
@Data
public class UserUpdateRequest {
    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Integer userType;
    private Integer status;
    private Long avatar;
    /** 所属公司ID */
    private Long companyId;
    /** 角色ID列表 */
    private List<Long> roleIds;
}
