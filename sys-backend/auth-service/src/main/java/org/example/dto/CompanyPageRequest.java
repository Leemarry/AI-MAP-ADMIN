package org.example.dto;

import lombok.Data;

/**
 * 公司分页查询请求
 */
@Data
public class CompanyPageRequest {
    /** 页码 */
    private Integer page = 1;
    /** 每页数量 */
    private Integer size = 10;
    /** 公司名称搜索 */
    private String companyName;
}
