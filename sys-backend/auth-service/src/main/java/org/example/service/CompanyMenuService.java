package org.example.service;

import java.util.List;

/**
 * 公司菜单授权服务接口
 */
public interface CompanyMenuService {

    /** 为公司授权菜单 */
    void assignCompanyMenus(Long companyId, List<Long> menuIds);

    /** 查询公司已授权的菜单ID列表 */
    List<Long> getCompanyMenuIds(Long companyId);
}
