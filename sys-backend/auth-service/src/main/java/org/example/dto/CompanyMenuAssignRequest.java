package org.example.dto;

import lombok.Data;
import java.util.List;

/**
 * 公司菜单授权请求DTO
 */
@Data
public class CompanyMenuAssignRequest {
    /** 公司ID */
    private Long companyId;
    /** 菜单ID列表 */
    private List<Long> menuIds;
}
