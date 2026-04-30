package org.example.dto;

import lombok.Data;

/**
 * 创建角色请求
 */
@Data
public class RoleCreateRequest {
    /** 角色编码 */
    private String roleCode;
    /** 角色名称 */
    private String roleName;
    /** 角色描述 */
    private String roleDesc;
    /** 角色状态 1=正常 0=禁用 */
    private Integer status;
    /** 排序 */
    private Integer sort;
    /** 所属公司ID（NULL表示全局角色） */
    private Long companyId;
}
