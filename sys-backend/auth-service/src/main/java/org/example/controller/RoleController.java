package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.RoleCreateRequest;
import org.example.dto.RolePageRequest;
import org.example.dto.RoleUpdateRequest;
import org.example.entity.Role;
import org.example.service.RoleService;
import org.example.utils.LogUtils;
import org.example.vo.RoleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /** 分页查询角色 */
    @GetMapping("/page")
    public Result<Map<String, Object>> pageRoles(RolePageRequest request) {
        try {
            Page<RoleVO> page = roleService.pageRoles(request);
            Map<String, Object> data = new HashMap<>();
            data.put("records", page.getRecords());
            data.put("total", page.getTotal());
            data.put("page", page.getCurrent());
            data.put("size", page.getSize());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "分页查询角色失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询角色列表（下拉选择用） */
    @GetMapping("/list")
    public Result<List<RoleVO>> listRoles(@RequestParam(required = false) Long companyId) {
        try {
            List<RoleVO> roles = roleService.listRoles(companyId);
            return Result.success(roles);
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "查询角色列表失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询角色详情 */
    @GetMapping("/{id}")
    public Result<RoleVO> getRoleById(@PathVariable Long id) {
        try {
            RoleVO role = roleService.getRoleById(id);
            if (role == null) {
                return Result.error("角色不存在");
            }
            return Result.success(role);
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "查询角色详情失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 创建角色 */
    @PostMapping
    public Result<Map<String, Object>> createRole(@RequestBody RoleCreateRequest request) {
        try {
            Role role = roleService.createRole(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", role.getId());
            data.put("roleName", role.getRoleName());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "创建角色失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 更新角色 */
    @PutMapping("/{id}")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody RoleUpdateRequest request) {
        try {
            roleService.updateRole(id, request);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "更新角色失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        try {
            roleService.deleteRole(id);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(RoleController.class, "删除角色失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
