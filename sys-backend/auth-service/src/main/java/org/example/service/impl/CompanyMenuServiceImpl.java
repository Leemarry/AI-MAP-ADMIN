package org.example.service.impl;

import org.example.entity.CompanyMenu;
import org.example.mapper.CompanyMenuMapper;
import org.example.service.CompanyMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公司菜单授权服务实现
 */
@Service
public class CompanyMenuServiceImpl implements CompanyMenuService {

    @Autowired
    private CompanyMenuMapper companyMenuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignCompanyMenus(Long companyId, List<Long> menuIds) {
        companyMenuMapper.deleteByCompanyId(companyId);
        if (menuIds != null && !menuIds.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            List<CompanyMenu> list = menuIds.stream().map(menuId -> {
                CompanyMenu cm = new CompanyMenu();
                cm.setCompanyId(companyId);
                cm.setMenuId(menuId);
                cm.setCreatedAt(now);
                cm.setUpdatedAt(now);
                return cm;
            }).collect(Collectors.toList());
            for (CompanyMenu cm : list) {
                companyMenuMapper.insert(cm);
            }
        }
    }

    @Override
    public List<Long> getCompanyMenuIds(Long companyId) {
        return companyMenuMapper.selectMenuIdsByCompanyId(companyId);
    }
}
