package org.example.service;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.map.ChatMapResponse;
import org.example.model.map.MapAgentCheckResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class MapAgentService {

    private static final Logger log = LoggerFactory.getLogger(MapAgentService.class);

    private final SequentialAgent mapChatWorkflow;
    private final ObjectMapper objectMapper;

    @Autowired
    public MapAgentService(@Qualifier("mapChatWorkflow") SequentialAgent mapChatWorkflow) {
        this.mapChatWorkflow = mapChatWorkflow;
        this.objectMapper = new ObjectMapper();
    }

    private RunnableConfig createRunnableConfig() {
        return RunnableConfig.builder()
                .threadId(UUID.randomUUID().toString())
                .build();
    }

    public ChatMapResponse processChat(String query) throws GraphRunnerException {
        log.info("收到地图对话请求: {}", query);

        Optional<OverAllState> result = mapChatWorkflow.invoke(query, createRunnableConfig());

        if (result.isPresent()) {
            OverAllState state = result.get();
            log.info("处理完成，状态数据: {}", state.data());

            Optional<Object> mapResponseOpt = state.value("map_response");
            if (mapResponseOpt.isPresent()) {
                try {
                    AssistantMessage assistantMessage = (AssistantMessage) mapResponseOpt.get();
                    String jsonText = assistantMessage.getText();
                    log.info("map_response 原始文本: {}", jsonText);
                    ChatMapResponse chatMapResponse = objectMapper.readValue(jsonText, ChatMapResponse.class);
                    log.info("地图响应生成成功");
                    return chatMapResponse;
                } catch (Exception e) {
                    log.error("解析 map_response 失败", e);
                }
            }

            Optional<Object> checkResultOpt = state.value("check_result");
            if (checkResultOpt.isPresent()) {
                try {
                    AssistantMessage assistantMessage = (AssistantMessage) checkResultOpt.get();
                    String jsonText = assistantMessage.getText();
                    log.info("check_result 原始文本: {}", jsonText);
                    MapAgentCheckResult checkResult = objectMapper.readValue(jsonText, MapAgentCheckResult.class);

                    ChatMapResponse response = new ChatMapResponse();
                    response.setRequestId(UUID.randomUUID().toString());
                    response.setReply(checkResult.getSuggestion());
                    response.setActions(null);
                    log.info("返回校验结果: {}", checkResult.getSuggestion());
                    return response;
                } catch (Exception e) {
                    log.error("解析 check_result 失败", e);
                }
            }
        } else {
            log.warn("返回结果为空");
        }

        ChatMapResponse response = new ChatMapResponse();
        response.setRequestId(UUID.randomUUID().toString());
        response.setReply("抱歉，处理失败，请稍后重试");
        return response;
    }
}
