package org.example.controller;

import org.example.common.Result;
import org.example.dto.MenuCreateRequest;
import org.example.dto.MenuUpdateRequest;
import org.example.entity.Menu;
import org.example.service.MenuService;
import org.example.utils.LogUtils;
import org.example.vo.MenuTreeVO;
import org.example.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 查询菜单树 */
    @GetMapping("/tree")
    public Result<List<MenuVO>> getMenuTree() {
        try {
            List<MenuVO> tree = menuService.getMenuTree();
            return Result.success(tree);
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "查询菜单树失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询菜单详情 */
    @GetMapping("/{id}")
    public Result<MenuVO> getMenuById(@PathVariable Long id) {
        try {
            MenuVO menu = menuService.getMenuById(id);
            if (menu == null) {
                return Result.error("菜单不存在");
            }
            return Result.success(menu);
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "查询菜单详情失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 创建菜单 */
    @PostMapping
    public Result<Map<String, Object>> createMenu(@RequestBody MenuCreateRequest request) {
        try {
            Menu menu = menuService.createMenu(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", menu.getId());
            data.put("menuName", menu.getMenuName());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "创建菜单失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 更新菜单 */
    @PutMapping("/{id}")
    public Result<Void> updateMenu(@PathVariable Long id, @RequestBody MenuUpdateRequest request) {
        try {
            menuService.updateMenu(id, request);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "更新菜单失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        try {
            menuService.deleteMenu(id);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "删除菜单失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 查询菜单树（用于角色权限分配） */
    @GetMapping("/tree-for-assign")
    public Result<List<MenuTreeVO>> getMenuTreeForAssign() {
        try {
            List<MenuTreeVO> tree = menuService.getMenuTreeForAssign();
            return Result.success(tree);
        } catch (Exception e) {
            LogUtils.error(MenuController.class, "查询菜单分配树失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
