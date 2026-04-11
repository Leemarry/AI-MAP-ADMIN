package org.example.service;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.TableGenerateRequest;
import org.example.model.TableAgentCheckResult;
import org.example.model.TableAgentGenerateResult;
import org.example.vo.TableGenerateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class TableAgentService {

    private static final Logger log = LoggerFactory.getLogger(TableAgentService.class);

    private final SequentialAgent tableCreateWorkflow;
    private final ObjectMapper objectMapper;

    @Autowired
    public TableAgentService(@Qualifier("tableCreateWorkflow") SequentialAgent tableCreateWorkflow) {
        this.tableCreateWorkflow = tableCreateWorkflow;
        this.objectMapper = new ObjectMapper();
    }

    private RunnableConfig createRunnableConfig() {
        return RunnableConfig.builder()
                .threadId(UUID.randomUUID().toString())
                .build();
    }

    public TableGenerateResponse generateTable(TableGenerateRequest request) throws GraphRunnerException {
        log.info("收到建表请求: 表名={}, 表描述={}, 用户描述={}",
                request.getTableName(), request.getTableDescription(), request.getUserDescription());

        String userInput = buildUserInput(request);
         Optional<OverAllState> result = tableCreateWorkflow.invoke(userInput, createRunnableConfig());

         TableGenerateResponse response = new TableGenerateResponse();

        if (result.isPresent()) {
            OverAllState state = result.get();
            log.info("处理完成，状态数据: {}", state.data());

            Optional<Object> generateResultOpt = state.value("generate_result");
            if (generateResultOpt.isPresent()) {
                try {
                    AssistantMessage assistantMessage = (AssistantMessage) generateResultOpt.get();
                    String jsonText = assistantMessage.getText();
                    log.info("generate_result 原始文本: {}", jsonText);
                    TableAgentGenerateResult generateResult = objectMapper.readValue(jsonText, TableAgentGenerateResult.class);

                    response.setCanCreate(generateResult.getCanCreate());
                    response.setTableName(generateResult.getTableName());
                    response.setTableDescription(generateResult.getTableDescription());
                    response.setTableStructure(generateResult.getTableStructure());
                    response.setCreateSql(generateResult.getCreateSql());
                    response.setAiSuggestions(generateResult.getMessage());

                    log.info("SQL生成成功: {}", generateResult.getCreateSql());
                    return response;
                } catch (Exception e) {
                    log.error("解析 generate_result 失败", e);
                }
            }

            Optional<Object> checkResultOpt = state.value("check_result");
            if (checkResultOpt.isPresent()) {
                try {
                    AssistantMessage assistantMessage = (AssistantMessage) checkResultOpt.get();
                    String jsonText = assistantMessage.getText();
                    log.info("check_result 原始文本: {}", jsonText);
                    TableAgentCheckResult checkResult = objectMapper.readValue(jsonText, TableAgentCheckResult.class);

                    response.setCanCreate(checkResult.getCanCreate());
                    response.setAiSuggestions(checkResult.getMessage());
                    response.setTableStructure(null);
                    response.setCreateSql(null);

                    log.info("返回校验结果: {}", checkResult.getMessage());
                    return response;
                } catch (Exception e) {
                    log.error("解析 check_result 失败", e);
                }
            }
        } else {
            log.warn("返回结果为空");
        }

        response.setCanCreate(false);
        response.setAiSuggestions("处理失败，请稍后重试");
        return response;
    }

    private String buildUserInput(TableGenerateRequest request) {
        StringBuilder sb = new StringBuilder();
        if (request.getTableName() != null && !request.getTableName().isEmpty()) {
            sb.append("表名：").append(request.getTableName()).append("\n");
        }
        if (request.getTableDescription() != null && !request.getTableDescription().isEmpty()) {
            sb.append("表描述：").append(request.getTableDescription()).append("\n");
        }
        if (request.getRelatedTables() != null && !request.getRelatedTables().isEmpty()) {
            sb.append("关联表：").append(String.join(", ", request.getRelatedTables())).append("\n");
        }
        if (request.getUserDescription() != null && !request.getUserDescription().isEmpty()) {
            sb.append("用户描述：").append(request.getUserDescription());
        }
        return sb.toString();
    }
}
