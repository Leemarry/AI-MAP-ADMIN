package org.example.dto;

import lombok.Data;

/**
 * 角色分页查询请求
 */
@Data
public class RolePageRequest {
    /** 页码 */
    private Integer page = 1;
    /** 每页数量 */
    private Integer size = 10;
    /** 角色名称搜索 */
    private String roleName;
    /** 角色编码搜索 */
    private String roleCode;
    /** 所属公司ID筛选 */
    private Long companyId;
}
