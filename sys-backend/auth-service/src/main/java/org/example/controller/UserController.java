package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.UserCreateRequest;
import org.example.dto.UserPageRequest;
import org.example.dto.UserUpdateRequest;
import org.example.entity.Department;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.service.UserService;
import org.example.utils.LogUtils;
import org.example.vo.UserDetailVO;
import org.example.vo.UserInfoVO;
import org.example.vo.UserSimpleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<List<UserInfoVO>> getAllUsers() {
        List<UserInfoVO> users = userService.getAllUsers();
        return Result.success(users);
    }

    @GetMapping("/page")
    public Result<Map<String, Object>> pageUsers(UserPageRequest request) {
        try {
            Page<UserDetailVO> page = userService.pageUsers(request);
            Map<String, Object> data = new HashMap<>();
            data.put("records", page.getRecords());
            data.put("total", page.getTotal());
            data.put("page", page.getCurrent());
            data.put("size", page.getSize());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(UserController.class, "分页查询用户失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public Result<UserDetailVO> getUserDetailById(@PathVariable Long userId) {
        try {
            UserDetailVO user = userService.getUserDetailById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            LogUtils.error(UserController.class, "查询用户详情失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<Map<String, Object>> createUser(@RequestBody UserCreateRequest request) {
        try {
            User user = userService.createUser(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("nickname", user.getNickname());
            return Result.success(data);
        } catch (Exception e) {
            String errorMsg = getActualErrorMessage(e);
            LogUtils.error(UserController.class, "创建用户失败: " + errorMsg);
            return Result.error(errorMsg);
        }
    }

    @PutMapping("/{userId}")
    public Result<Void> updateUser(@PathVariable Long userId, @RequestBody UserUpdateRequest request) {
        try {
            userService.updateUser(userId, request);
            return Result.success();
        } catch (Exception e) {
            String errorMsg = getActualErrorMessage(e);
            LogUtils.error(UserController.class, "更新用户失败: " + errorMsg);
            return Result.error(errorMsg);
        }
    }

    @DeleteMapping("/{userId}")
    public Result<Void> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return Result.success();
        } catch (Exception e) {
            String errorMsg = getActualErrorMessage(e);
            LogUtils.error(UserController.class, "删除用户失败: " + errorMsg);
            return Result.error(errorMsg);
        }
    }

    private String getActualErrorMessage(Exception e) {
        Throwable cause = e.getCause();
        while (cause != null) {
            if (cause instanceof RuntimeException) {
                String msg = cause.getMessage();
                if (msg != null && !msg.contains("invocation error")) {
                    return msg;
                }
            }
            cause = cause.getCause();
        }
        return e.getMessage();
    }

    @PostMapping("/batch")
    public Result<List<UserSimpleVO>> getUsersByIds(@RequestBody List<Long> userIds) {
        List<UserSimpleVO> users = userService.getUsersByIds(userIds);
        return Result.success(users);
    }

    @GetMapping("/{userId}/roles")
    public Result<List<Role>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = userService.getUserRoles(userId);
        return Result.success(roles);
    }

    /** 为用户分配角色 */
    @PostMapping("/{userId}/roles")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        try {
            userService.assignRoles(userId, roleIds);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(UserController.class, "分配角色失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{userId}/departments")
    public Result<List<Department>> getUserDepartments(@PathVariable Long userId) {
        List<Department> departments = userService.getUserDepartments(userId);
        return Result.success(departments);
    }
}
