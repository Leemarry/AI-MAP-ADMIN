package org.example.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户详情 VO
 * 
 * 功能说明：
 * - 封装用户完整信息返回给前端
 * - 包含头像 URL（通过远程调用 file-service 获取）
 * - 不包含密码、salt 等敏感信息
 * 
 * 字段说明：
 * - id: 用户 ID
 * - username: 用户名
 * - nickname: 昵称
 * - email: 邮箱
 * - phone: 手机号
 * - avatar: 头像文件 ID
 * - avatarUrl: 头像完整访问 URL（预签名）
 * - gender: 性别（0-未知，1-男，2-女）
 * - userType: 用户类型（1-管理员，2-普通用户）
 * - status: 状态（1-正常，0-禁用）
 * - createdAt: 创建时间
 */
@Data
public class UserDetailVO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Long avatar;
    private String avatarUrl;
    private Integer gender;
    private Integer userType;
    private Integer status;
    private LocalDateTime createdAt;
    /** 所属公司ID */
    private Long companyId;
    /** 所属公司名称 */
    private String companyName;
    /** 角色名称列表 */
    private List<String> roleNames;
}
