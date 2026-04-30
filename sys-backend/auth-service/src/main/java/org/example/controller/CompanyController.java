package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.CompanyCreateRequest;
import org.example.dto.CompanyPageRequest;
import org.example.dto.CompanyUpdateRequest;
import org.example.entity.Company;
import org.example.service.CompanyService;
import org.example.utils.LogUtils;
import org.example.vo.CompanyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公司管理控制器
 */
@RestController
@RequestMapping("/company")
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    /** 分页查询公司 */
    @GetMapping("/page")
    public Result<Map<String, Object>> pageCompanies(CompanyPageRequest request) {
        try {
            Page<CompanyVO> page = companyService.pageCompanies(request);
            Map<String, Object> data = new HashMap<>();
            data.put("records", page.getRecords());
            data.put("total", page.getTotal());
            data.put("page", page.getCurrent());
            data.put("size", page.getSize());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "分页查询公司失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询公司详情 */
    @GetMapping("/{companyId}")
    public Result<CompanyVO> getCompanyById(@PathVariable Long companyId) {
        try {
            CompanyVO company = companyService.getCompanyById(companyId);
            if (company == null) {
                return Result.error("公司不存在");
            }
            return Result.success(company);
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "查询公司详情失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 创建公司 */
    @PostMapping
    public Result<Map<String, Object>> createCompany(@RequestBody CompanyCreateRequest request) {
        try {
            Company company = companyService.createCompany(request);
            Map<String, Object> data = new HashMap<>();
            data.put("companyId", company.getCompanyId());
            data.put("companyName", company.getCompanyName());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "创建公司失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 更新公司 */
    @PutMapping("/{companyId}")
    public Result<Void> updateCompany(@PathVariable Long companyId, @RequestBody CompanyUpdateRequest request) {
        try {
            companyService.updateCompany(companyId, request);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "更新公司失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 删除公司 */
    @DeleteMapping("/{companyId}")
    public Result<Void> deleteCompany(@PathVariable Long companyId) {
        try {
            companyService.deleteCompany(companyId);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "删除公司失败: " + e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /** 查询所有公司列表（下拉选择用） */
    @GetMapping("/list")
    public Result<List<CompanyVO>> listAllCompanies() {
        try {
            List<CompanyVO> companies = companyService.listAllCompanies();
            return Result.success(companies);
        } catch (Exception e) {
            LogUtils.error(CompanyController.class, "查询公司列表失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
