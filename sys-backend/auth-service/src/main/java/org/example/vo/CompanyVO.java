package org.example.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公司信息VO
 */
@Data
public class CompanyVO {
    /** 公司ID */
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
    /** logo预览URL */
    private String logoUrl;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
}
