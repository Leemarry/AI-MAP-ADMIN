package org.example.controller;

import org.example.common.Result;
import org.example.entity.Department;
import org.example.entity.Role;
import org.example.service.UserService;
import org.example.vo.UserInfoVO;
import org.example.vo.UserSimpleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/{userId}")
    public Result<UserInfoVO> getUserById(@PathVariable Long userId) {
        UserInfoVO user = userService.getUserById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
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

    @GetMapping("/{userId}/departments")
    public Result<List<Department>> getUserDepartments(@PathVariable Long userId) {
        List<Department> departments = userService.getUserDepartments(userId);
        return Result.success(departments);
    }
}
