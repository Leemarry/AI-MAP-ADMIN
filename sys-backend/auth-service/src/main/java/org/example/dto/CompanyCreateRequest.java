package org.example.dto;

import lombok.Data;

/**
 * 创建公司请求
 */
@Data
public class CompanyCreateRequest {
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
}
