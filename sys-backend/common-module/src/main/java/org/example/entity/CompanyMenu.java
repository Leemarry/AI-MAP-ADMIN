package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公司菜单授权实体类
 */
@Data
@TableName("sys_company_menu")
public class CompanyMenu {

    /** 关联ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 公司ID */
    private Long companyId;

    /** 菜单ID */
    private Long menuId;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
