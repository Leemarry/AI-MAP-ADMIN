package org.example.dto;

import lombok.Data;

/**
 * 更新角色请求
 */
@Data
public class RoleUpdateRequest {
    /** 角色编码 */
    private String roleCode;
    /** 角色名称 */
    private String roleName;
    /** 角色描述 */
    private String roleDesc;
    /** 角色状态 */
    private Integer status;
    /** 排序 */
    private Integer sort;
    /** 所属公司ID */
    private Long companyId;
}
