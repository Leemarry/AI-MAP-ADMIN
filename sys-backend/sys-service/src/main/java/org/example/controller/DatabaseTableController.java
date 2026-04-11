package org.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.DatabaseTableCreateRequest;
import org.example.dto.DatabaseTablePageRequest;
import org.example.entity.DatabaseTable;
import org.example.service.DatabaseTableService;
import org.example.utils.LogUtils;
import org.example.vo.DatabaseTableVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/database-table")
public class DatabaseTableController {

    @Autowired
    private DatabaseTableService databaseTableService;


    @GetMapping("/page")
    public Result<Map<String, Object>> pageDatabaseTables(DatabaseTablePageRequest request) {
        try {
            Page<DatabaseTableVO> page = databaseTableService.pageDatabaseTables(request);
            Map<String, Object> data = new HashMap<>();
            data.put("records", page.getRecords());
            data.put("total", page.getTotal());
            data.put("page", page.getCurrent());
            data.put("size", page.getSize());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(DatabaseTableController.class, "分页查询数据库表配置失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<DatabaseTableVO> getDatabaseTableById(@PathVariable Long id) {
        try {
            DatabaseTableVO databaseTable = databaseTableService.getDatabaseTableById(id);
            if (databaseTable == null) {
                return Result.error("数据库表配置不存在");
            }
            return Result.success(databaseTable);
        } catch (Exception e) {
            LogUtils.error(DatabaseTableController.class, "查询数据库表配置详情失败: " + e.getMessage());
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<Map<String, Object>> createDatabaseTable(@RequestBody DatabaseTableCreateRequest request) {
        try {
            DatabaseTable databaseTable = databaseTableService.createDatabaseTable(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", databaseTable.getId());
            data.put("tableName", databaseTable.getTableName());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(DatabaseTableController.class, "创建数据库表配置失败: " + e.getMessage());
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteDatabaseTable(@PathVariable Long id) {
        try {
            databaseTableService.deleteDatabaseTable(id);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(DatabaseTableController.class, "删除数据库表配置失败: " + e.getMessage());
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/ip-list")
    public Result<List<String>> getIpList() {
        try {
            List<String> ipList = databaseTableService.getIpList();
            return Result.success(ipList);
        } catch (Exception e) {
            LogUtils.error(DatabaseTableController.class, "获取IP列表失败: " + e.getMessage());
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}