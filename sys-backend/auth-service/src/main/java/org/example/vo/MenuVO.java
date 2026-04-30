package org.example.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单VO（树形结构）
 */
@Data
public class MenuVO {
    /** 菜单ID */
    private Long id;
    /** 父菜单ID */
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
    /** 状态 */
    private Integer status;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
    /** 子菜单列表 */
    private List<MenuVO> children;
}
