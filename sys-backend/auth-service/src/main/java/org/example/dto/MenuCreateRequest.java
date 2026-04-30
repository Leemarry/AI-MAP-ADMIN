package org.example.dto;

import lombok.Data;

/**
 * 创建菜单请求
 */
@Data
public class MenuCreateRequest {
    /** 父菜单ID（0表示顶级菜单） */
    private Long parentId;
    /** 菜单名称 */
    private String menuName;
    /** 菜单编码 */
    private String menuCode;
    /** 菜单类型 1=目录 2=菜单 3=按钮 */
    private Integer menuType;
    /** 路由路径 */
    private String path;
    /** 菜单图标 */
    private String icon;
    /** 排序 */
    private Integer sort;
    /** 状态 1=正常 0=禁用 */
    private Integer status;
}
