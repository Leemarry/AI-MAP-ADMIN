package org.example.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜单树VO（用于角色权限分配勾选）
 */
@Data
public class MenuTreeVO {
    /** 菜单ID */
    private Long id;
    /** 父菜单ID */
    private Long parentId;
    /** 菜单名称 */
    private String menuName;
    /** 菜单编码 */
    private String menuCode;
    /** 菜单类型 */
    private Integer menuType;
    /** 子菜单列表 */
    private List<MenuTreeVO> children;
}
