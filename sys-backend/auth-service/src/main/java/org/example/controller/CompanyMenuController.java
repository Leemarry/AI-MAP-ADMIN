package org.example.controller;

import org.example.common.Result;
import org.example.dto.CompanyMenuAssignRequest;
import org.example.service.CompanyMenuService;
import org.example.utils.LogUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公司菜单授权控制器
 */
@RestController
@RequestMapping("/company-menu")
public class CompanyMenuController {

    @Autowired
    private CompanyMenuService companyMenuService;

    /** 为公司授权菜单 */
    @PostMapping("/assign")
    public Result<Void> assignCompanyMenus(@RequestBody CompanyMenuAssignRequest request) {
        try {
            companyMenuService.assignCompanyMenus(request.getCompanyId(), request.getMenuIds());
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(CompanyMenuController.class, "授权公司菜单失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 查询公司已授权的菜单ID列表 */
    @GetMapping("/company/{companyId}")
    public Result<List<Long>> getCompanyMenuIds(@PathVariable Long companyId) {
        try {
            List<Long> menuIds = companyMenuService.getCompanyMenuIds(companyId);
            return Result.success(menuIds);
        } catch (Exception e) {
            LogUtils.error(CompanyMenuController.class, "查询公司菜单授权失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
