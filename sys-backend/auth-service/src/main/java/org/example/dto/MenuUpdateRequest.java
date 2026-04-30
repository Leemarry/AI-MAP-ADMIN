package org.example.dto;

import lombok.Data;

/**
 * 更新菜单请求
 */
@Data
public class MenuUpdateRequest {
    /** 父菜单ID */
    private Long parentId;
    /** 菜单名称 */
    private String menuName;
    /** 菜单编码 */
    private String menuCode;
    /** 菜单类型 */
    private Integer menuType;
    /** 路由路径 */
    private String path;
    /** 菜单图标 */
    private String icon;
    /** 排序 */
    private Integer sort;
    /** 状态 */
    private Integer status;
}
