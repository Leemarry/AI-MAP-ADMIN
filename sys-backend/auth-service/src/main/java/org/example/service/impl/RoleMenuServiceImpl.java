package org.example.service.impl;

import org.example.dto.RoleMenuAssignRequest;
import org.example.entity.Role;
import org.example.entity.RoleMenu;
import org.example.mapper.CompanyMenuMapper;
import org.example.mapper.RoleMapper;
import org.example.mapper.RoleMenuMapper;
import org.example.service.MenuService;
import org.example.service.RoleMenuService;
import org.example.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色菜单服务实现
 */
@Service
public class RoleMenuServiceImpl implements RoleMenuService {

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private MenuService menuService;

    @Autowired
    private CompanyMenuMapper companyMenuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(RoleMenuAssignRequest request) {
        Long roleId = request.getRoleId();
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        roleMenuMapper.deleteByRoleId(roleId);
        if (request.getMenuIds() != null && !request.getMenuIds().isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            List<RoleMenu> roleMenus = request.getMenuIds().stream().map(menuId -> {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                rm.setCreatedAt(now);
                rm.setUpdatedAt(now);
                return rm;
            }).collect(Collectors.toList());
            for (RoleMenu rm : roleMenus) {
                roleMenuMapper.insert(rm);
            }
        }
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return roleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    public List<MenuVO> getUserMenuTree(Long userId) {
        List<Role> roles = roleMapper.selectRolesByUserId(userId);
        if (roles == null || roles.isEmpty()) {
            return new ArrayList<>();
        }
        List<Role> enabledRoles = roles.stream()
                .filter(role -> role.getStatus() != null && role.getStatus() == 1)
                .collect(Collectors.toList());
        if (enabledRoles.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> roleIds = enabledRoles.stream().map(Role::getId).collect(Collectors.toList());
        List<MenuVO> menus = menuService.getUserMenuTree(roleIds);

        boolean isSuperAdmin = enabledRoles.stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode()));
        if (isSuperAdmin) {
            return menus;
        }

        Long companyId = enabledRoles.stream()
                .map(Role::getCompanyId)
                .filter(cid -> cid != null)
                .findFirst()
                .orElse(null);

        if (companyId != null) {
            List<Long> authorizedMenuIds = companyMenuMapper.selectMenuIdsByCompanyId(companyId);
            if (authorizedMenuIds != null && !authorizedMenuIds.isEmpty()) {
                filterMenusByAuthorized(menus, authorizedMenuIds);
            } else {
                return new ArrayList<>();
            }
        }

        return menus;
    }

    /** 递归过滤菜单，仅保留公司授权的菜单 */
    private void filterMenusByAuthorized(List<MenuVO> menus, List<Long> authorizedMenuIds) {
        menus.removeIf(menu -> !authorizedMenuIds.contains(menu.getId()));
        for (MenuVO menu : menus) {
            if (menu.getChildren() != null) {
                filterMenusByAuthorized(menu.getChildren(), authorizedMenuIds);
            }
        }
    }
}
