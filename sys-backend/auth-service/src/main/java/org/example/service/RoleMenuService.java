package org.example.service;

import org.example.dto.RoleMenuAssignRequest;
import org.example.vo.MenuVO;

import java.util.List;

/**
 * 角色菜单服务接口
 */
public interface RoleMenuService {
    /** 为角色分配菜单 */
    void assignMenus(RoleMenuAssignRequest request);
    /** 查询角色已分配的菜单ID列表 */
    List<Long> getRoleMenuIds(Long roleId);
    /** 查询用户的菜单树 */
    List<MenuVO> getUserMenuTree(Long userId);
}
