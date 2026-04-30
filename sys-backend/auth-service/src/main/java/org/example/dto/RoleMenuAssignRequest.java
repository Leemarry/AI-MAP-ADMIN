package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 角色菜单分配请求
 */
@Data
public class RoleMenuAssignRequest {
    /** 角色ID */
    private Long roleId;
    /** 菜单ID列表 */
    private List<Long> menuIds;
}
