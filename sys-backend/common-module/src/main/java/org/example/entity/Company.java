package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公司实体类
 */
@Data
@TableName("sys_company")
public class Company {
    
    /** 公司ID */
    @TableId(type = IdType.AUTO)
    private Long companyId;
    
    /** 公司名称 */
    private String companyName;
    
    /** 公司地址 */
    private String companyAddress;
    
    /** 公司联系人 */
    private String companyContact;
    
    /** 公司电话 */
    private String companyPhone;
    
    /** 公司邮箱 */
    private String companyEmail;
    
    /** 公司简介 */
    private String companyIntro;
    
    /** 公司logo附件ID */
    private Long logoId;
    
    /** 创建时间 */
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    private LocalDateTime updatedAt;
    
    /** 删除时间（软删除） */
    @TableLogic
    private LocalDateTime deletedAt;
}
