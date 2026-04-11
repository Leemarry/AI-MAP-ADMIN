package org.example.controller;

import org.example.common.Result;
import org.example.dto.TableGenerateRequest;
import org.example.service.TableAgentService;
import org.example.vo.TableGenerateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sql")
public class SqlController {

    private static final Logger log = LoggerFactory.getLogger(SqlController.class);

    private final TableAgentService tableAgentService;

    @Autowired
    public SqlController(TableAgentService tableAgentService) {
        this.tableAgentService = tableAgentService;
    }

    @PostMapping("/generate")
    public Result<TableGenerateResponse> generate(@RequestBody TableGenerateRequest request) {
        log.info("收到生成表结构请求: {}", request);

        if (request.getUserDescription() == null || request.getUserDescription().isEmpty()) {
            return Result.error("用户描述不能为空");
        }

        try {
            TableGenerateResponse response = tableAgentService.generateTable(request);
            return Result.success(response);
        } catch (Exception e) {
            log.error("生成表结构失败", e);
            return Result.error("生成表结构失败: " + e.getMessage());
        }
    }
}
