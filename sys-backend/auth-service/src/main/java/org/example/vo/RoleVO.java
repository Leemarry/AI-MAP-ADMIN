package org.example.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色VO
 */
@Data
public class RoleVO {
    /** 角色ID */
    private Long id;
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
    /** 所属公司名称 */
    private String companyName;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
    /** 已分配的菜单ID列表 */
    private List<Long> menuIds;
}
