package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
@TableName("sys_menu")
public class Menu {
    
    /** 菜单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 父菜单ID（0表示顶级菜单） */
    private Long parentId;
    
    /** 菜单名称 */
    private String menuName;
    
    /** 菜单编码（唯一标识） */
    private String menuCode;
    
    /** 菜单类型 1=目录 2=菜单 3=按钮 */
    private Integer menuType;
    
    /** 路由路径 */
    private String path;
    
    /** 菜单图标 */
    private String icon;
    
    /** 排序（数字越小越靠前） */
    private Integer sort;
    
    /** 状态 1=正常 0=禁用 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    private LocalDateTime updatedAt;
    
    /** 删除时间（软删除） */
    @TableLogic
    private LocalDateTime deletedAt;
    
    /** 子菜单列表（非数据库字段） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<Menu> children;
}
