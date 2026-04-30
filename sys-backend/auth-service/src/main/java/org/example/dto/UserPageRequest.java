package org.example.dto;

import lombok.Data;

/**
 * 用户分页查询请求 DTO
 * 
 * 功能说明：
 * - 封装用户列表分页查询的请求参数
 * - 支持多条件组合筛选
 * 
 * 查询条件说明：
 * - page: 页码，默认 1
 * - size: 每页条数，默认 10
 * - username: 用户名（模糊查询）
 * - nickname: 昵称（模糊查询）
 * - status: 状态（1-正常，0-禁用）
 * - gender: 性别（0-未知，1-男，2-女）
 * - userType: 用户类型（1-管理员，2-普通用户）
 */
@Data
public class UserPageRequest {
    private Integer page = 1;
    private Integer size = 10;
    private String username;
    private String nickname;
    private Integer status;
    private Integer gender;
    private Integer userType;
    /** 所属公司ID筛选 */
    private Long companyId;
}
