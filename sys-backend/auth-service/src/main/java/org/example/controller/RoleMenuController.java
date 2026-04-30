package org.example.controller;

import org.example.common.Result;
import org.example.dto.RoleMenuAssignRequest;
import org.example.service.RoleMenuService;
import org.example.utils.LogUtils;
import org.example.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色菜单关联控制器
 */
@RestController
@RequestMapping("/role-menu")
public class RoleMenuController {

    @Autowired
    private RoleMenuService roleMenuService;

    /** 为角色分配菜单 */
    @PostMapping("/assign")
    public Result<Void> assignMenus(@RequestBody RoleMenuAssignRequest request) {
        try {
            roleMenuService.assignMenus(request);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(RoleMenuController.class, "分配菜单权限失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 查询角色已分配的菜单ID列表 */
    @GetMapping("/role/{roleId}")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        try {
            List<Long> menuIds = roleMenuService.getRoleMenuIds(roleId);
            return Result.success(menuIds);
        } catch (Exception e) {
            LogUtils.error(RoleMenuController.class, "查询角色菜单失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询当前用户的菜单树 */
    @GetMapping("/user-menus")
    public Result<List<MenuVO>> getUserMenuTree(@RequestHeader("X-User-Id") Long userId) {
        try {
            List<MenuVO> menus = roleMenuService.getUserMenuTree(userId);
            return Result.success(menus);
        } catch (Exception e) {
            LogUtils.error(RoleMenuController.class, "查询用户菜单失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
