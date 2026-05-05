package org.example.service;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.factory.DynamicAgentFactory;
import org.example.model.chat.ChatMetadata;
import org.example.model.chat.ChatRequest;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;

import java.util.*;

/**
 * 聊天服务
 * 核心流式输出逻辑：将智能体的各种 OutputType 映射为标准 SSE JSON 格式
 */
@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ReactAgent chatAgent;
    private final ChatHistoryStorageService historyStorage;
    private final DynamicAgentFactory dynamicAgentFactory;
    private final ObjectMapper objectMapper;

    @Autowired
    public ChatService(
            @Qualifier("ChatAgent") ReactAgent chatAgent,
            ChatHistoryStorageService historyStorage,
            DynamicAgentFactory dynamicAgentFactory) {
        this.chatAgent = chatAgent;
        this.historyStorage = historyStorage;
        this.dynamicAgentFactory = dynamicAgentFactory;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 流式聊天核心方法
     * 使用 .handle() 操作符将各种 OutputType 映射为 SSE event：
     * - AGENT_MODEL_STREAMING + textContent → messageType=ASSISTANT_STREAMING, textContent 增量
     * - AGENT_MODEL_STREAMING + reasoningContent → messageType=ASSISTANT_STREAMING, reasoningContent 增量
     * - AGENT_MODEL_FINISHED → messageType=ASSISTANT_FINISHED
     * - 工具调用（AssistantMessage.hasToolCalls）→ messageType=TOOL_CALL
     * - AGENT_TOOL_FINISHED → messageType=TOOL_RESULT
     *
     * @param request 聊天请求
     * @return Flux<ServerSentEvent<String>> 标准 SSE 流
     */
    public Flux<ServerSentEvent<String>> streamChat(ChatRequest request) {
        String message = request.getMessage();
        String threadId = request.getThreadId();
        ChatMetadata metadata = request.getMetadata();

        boolean needDynamic = metadata != null && metadata.hasAnyEnabled();
        Agent agentToUse = needDynamic ? dynamicAgentFactory.createAgent(metadata) : chatAgent;

        if (threadId == null || threadId.isBlank()) {
            threadId = UUID.randomUUID().toString();
            log.info("生成新的 threadId: {}", threadId);
        }

        final String finalThreadId = threadId;

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId(finalThreadId)
                .addMetadata("_MERGE_REASONING_CONTENT_", true)
                .build();

        UserMessage userMessage = new UserMessage(message);
        historyStorage.saveUserMessage(userMessage, finalThreadId);

        log.info("开始流式聊天, message: {}, threadId: {}", message, finalThreadId);

        try {
            return agentToUse.stream(message, runnableConfig)
                    .doOnNext(nodeOutput -> {
                        if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                            historyStorage.saveNodeOutput(nodeOutput, finalThreadId);
                            String node = nodeOutput.node();
                            String agentName = nodeOutput.agent();
                            Message outputMessage = streamingOutput.message();
                            if (outputMessage instanceof AssistantMessage assistantMessage) {
                                if (assistantMessage.hasToolCalls()) {
                                    for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                        log.info("🔧 [{}] 调用工具 {} -> {}", agentName, tc.name(), tc.arguments());
                                    }
                                }
                                if (assistantMessage.getMetadata() != null
                                        && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                    log.info("💭 [{}]: {}", agentName, assistantMessage.getMetadata().get("reasoningContent"));
                                }
                            } else if (outputMessage instanceof ToolResponseMessage trm) {
                                for (ToolResponseMessage.ToolResponse resp : trm.getResponses()) {
                                    log.info("🔧 [{}] 工具返回 {} -> {}", agentName, resp.name(), resp.responseData());
                                }
                            }
                        }
                    })
                    .<ServerSentEvent<String>>handle((nodeOutput, sink) -> {
                        if (!(nodeOutput instanceof StreamingOutput<?> streamingOutput)) {
                            return;
                        }

                        OutputType outputType = streamingOutput.getOutputType();
                        Message outputMessage = streamingOutput.message();
                        String currentAgentName = nodeOutput.agent();

                        Map<String, Object> eventData = new HashMap<>();
                        eventData.put("timestamp", System.currentTimeMillis());
                        if (currentAgentName != null && !currentAgentName.isEmpty()) {
                            eventData.put("agentName", currentAgentName);
                        }

                        boolean shouldEmit = true;
                        String eventType = null;

                        switch (outputType) {
                            case AGENT_MODEL_STREAMING -> {
                                if (outputMessage instanceof AssistantMessage assistantMessage) {
                                    if (assistantMessage.hasToolCalls()) {
                                        // 有工具调用时，发射 TOOL_CALL 事件
                                        eventData.put("messageType", "TOOL_CALL");
                                        List<Map<String, Object>> toolCalls = new ArrayList<>();
                                        for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                            Map<String, Object> toolCall = new HashMap<>();
                                            toolCall.put("id", tc.id());
                                            toolCall.put("type", "function");
                                            Map<String, String> function = new HashMap<>();
                                            function.put("name", tc.name());
                                            function.put("arguments", tc.arguments());
                                            toolCall.put("function", function);
                                            toolCalls.add(toolCall);
                                        }
                                        eventData.put("toolCalls", toolCalls);
                                    } else {
                                        // 纯文本/思考输出，发射 ASSISTANT_STREAMING
                                        String text = assistantMessage.getText();
                                        if (text != null && !text.isEmpty()) {
                                            eventData.put("textContent", text);
                                        }
                                        if (assistantMessage.getMetadata() != null
                                                && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                            eventData.put("reasoningContent",
                                                    assistantMessage.getMetadata().get("reasoningContent"));
                                        }
                                        // 如果只有 timestamp 一个字段，说明既没有文本也没有思考内容，不发射
                                        if (eventData.size() <= 1) {
                                            shouldEmit = false;
                                        } else {
                                            eventData.put("messageType", "ASSISTANT_STREAMING");
                                        }
                                    }
                                } else {
                                    shouldEmit = false;
                                }
                            }
                            case AGENT_MODEL_FINISHED -> {
                                if (outputMessage instanceof AssistantMessage assistantMessage
                                        && assistantMessage.hasToolCalls()) {
                                    // 完成但有工具调用，发射 TOOL_CALL
                                    eventData.put("messageType", "TOOL_CALL");
                                    List<Map<String, Object>> toolCalls = new ArrayList<>();
                                    for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                        Map<String, Object> toolCall = new HashMap<>();
                                        toolCall.put("id", tc.id());
                                        toolCall.put("type", "function");
                                        Map<String, String> function = new HashMap<>();
                                        function.put("name", tc.name());
                                        function.put("arguments", tc.arguments());
                                        toolCall.put("function", function);
                                        toolCalls.add(toolCall);
                                    }
                                    eventData.put("toolCalls", toolCalls);
                                } else {
                                    // 完成状态，发射 ASSISTANT_FINISHED
                                    eventData.put("messageType", "ASSISTANT_FINISHED");
                                    // 专家模式下设置 SSE event 类型
                                    if (metadata != null && metadata.getExpertMode() != null) {
                                        eventType = "expert-mode-" + metadata.getExpertMode();
                                    }
                                    if (outputMessage instanceof AssistantMessage assistantMessage) {
                                        String text = assistantMessage.getText();
                                        if (text != null && !text.isEmpty()) {
                                            eventData.put("textContent", text);
                                        }
                                        if (assistantMessage.getMetadata() != null) {
                                            if (assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                                eventData.put("reasoningContent",
                                                        assistantMessage.getMetadata().get("reasoningContent"));
                                            }
                                            if (assistantMessage.getMetadata().containsKey("finishReason")) {
                                                eventData.put("finishReason",
                                                        assistantMessage.getMetadata().get("finishReason"));
                                            }
                                            eventData.put("metadata", assistantMessage.getMetadata());
                                        }
                                    }
                                }
                            }
                            case AGENT_TOOL_FINISHED -> {
                                if (outputMessage instanceof ToolResponseMessage trm) {
                                    // 工具执行完成，发射 TOOL_RESULT
                                    eventData.put("messageType", "TOOL_RESULT");
                                    List<Map<String, Object>> toolResults = new ArrayList<>();
                                    for (ToolResponseMessage.ToolResponse resp : trm.getResponses()) {
                                        Map<String, Object> toolResult = new HashMap<>();
                                        toolResult.put("name", resp.name());
                                        toolResult.put("responseData", resp.responseData());
                                        toolResults.add(toolResult);
                                    }
                                    eventData.put("toolResults", toolResults);
                                } else {
                                    shouldEmit = false;
                                }
                            }
                            default -> shouldEmit = false;
                        }

                        if (shouldEmit) {
                            try {
                                String json = objectMapper.writeValueAsString(eventData);
                                ServerSentEvent.Builder<String> builder = ServerSentEvent.<String>builder().data(json);
                                if (eventType != null) {
                                    builder.event(eventType);
                                }
                                sink.next(builder.build());
                            } catch (Exception e) {
                                log.error("序列化SSE事件数据失败", e);
                            }
                        }
                    });

        } catch (GraphRunnerException e) {
            log.error("智能体执行失败", e);
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 分片流式聊天方法（优化版：累积字符后推送，避免逐字推送）
     * 与 streamChat 逻辑相同，但在 SSE 发射前累积 5-10 个字符后再推送
     *
     * @param request 聊天请求
     * @return Flux<ServerSentEvent<String>> 分片后的 SSE 流
     */
    public Flux<ServerSentEvent<String>> streamChatChunked(ChatRequest request) {
        String message = request.getMessage();
        String threadId = request.getThreadId();
        ChatMetadata metadata = request.getMetadata();

        boolean needDynamic = metadata != null && metadata.hasAnyEnabled();
        Agent agentToUse = needDynamic ? dynamicAgentFactory.createAgent(metadata) : chatAgent;

        if (threadId == null || threadId.isBlank()) {
            threadId = UUID.randomUUID().toString();
            log.info("生成新的 threadId: {}", threadId);
        }

        final String finalThreadId = threadId;

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId(finalThreadId)
                .addMetadata("_MERGE_REASONING_CONTENT_", true)
                .build();

        UserMessage userMessage = new UserMessage(message);
        historyStorage.saveUserMessage(userMessage, finalThreadId);

        log.info("开始分片流式聊天, message: {}, threadId: {}", message, finalThreadId);

        // 缓冲区 - 必须在 handle 外部定义，才能跨多次调用保持状态
        final StringBuilder textBuffer = new StringBuilder();
        final StringBuilder reasoningBuffer = new StringBuilder();
        final int CHUNK_SIZE = 8; // 累积 8 个字符后推送

        try {
            return agentToUse.stream(message, runnableConfig)
                    .doOnNext(nodeOutput -> {
                        if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                            historyStorage.saveNodeOutput(nodeOutput, finalThreadId);
                            String node = nodeOutput.node();
                            String agentName = nodeOutput.agent();
                            Message outputMessage = streamingOutput.message();
                            if (outputMessage instanceof AssistantMessage assistantMessage) {
                                if (assistantMessage.hasToolCalls()) {
                                    for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                        log.info("🔧 [{}] 调用工具 {} -> {}", agentName, tc.name(), tc.arguments());
                                    }
                                }
                                if (assistantMessage.getMetadata() != null
                                        && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                    log.info("💭 [{}]: {}", agentName, assistantMessage.getMetadata().get("reasoningContent"));
                                }
                            } else if (outputMessage instanceof ToolResponseMessage trm) {
                                for (ToolResponseMessage.ToolResponse resp : trm.getResponses()) {
                                    log.info("🔧 [{}] 工具返回 {} -> {}", agentName, resp.name(), resp.responseData());
                                }
                            }
                        }
                    })
                    .<ServerSentEvent<String>>handle((nodeOutput, sink) -> {
                        if (!(nodeOutput instanceof StreamingOutput<?> streamingOutput)) {
                            return;
                        }

                        OutputType outputType = streamingOutput.getOutputType();
                        Message outputMessage = streamingOutput.message();
                        String currentAgentName = nodeOutput.agent();

                        // old: 原来的逐字推送逻辑已注释，改为下方的分片推送逻辑
                        /* old - 逐字推送（已废弃）
                        Map<String, Object> eventData = new HashMap<>();
                        eventData.put("timestamp", System.currentTimeMillis());
                        boolean shouldEmit = true;

                        switch (outputType) {
                            case AGENT_MODEL_STREAMING -> {
                                if (outputMessage instanceof AssistantMessage assistantMessage) {
                                    String text = assistantMessage.getText();
                                    if (text != null && !text.isEmpty()) {
                                        eventData.put("textContent", text);
                                    }
                                    if (assistantMessage.getMetadata() != null
                                            && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                        eventData.put("reasoningContent",
                                                assistantMessage.getMetadata().get("reasoningContent"));
                                    }
                                    if (eventData.size() <= 1) {
                                        shouldEmit = false;
                                    } else {
                                        eventData.put("messageType", "ASSISTANT_STREAMING");
                                    }
                                }
                            }
                            case AGENT_MODEL_FINISHED -> {
                                eventData.put("messageType", "ASSISTANT_FINISHED");
                            }
                        }

                        if (shouldEmit) {
                            try {
                                String json = objectMapper.writeValueAsString(eventData);
                                sink.next(ServerSentEvent.<String>builder().data(json).build());
                            } catch (Exception e) {
                                log.error("序列化SSE事件数据失败", e);
                            }
                        }
                        */

                        // 新：分片推送逻辑 - 使用缓冲区累积字符
                        Map<String, Object> eventData = new HashMap<>();
                        eventData.put("timestamp", System.currentTimeMillis());
                        if (currentAgentName != null && !currentAgentName.isEmpty()) {
                            eventData.put("agentName", currentAgentName);
                        }
                        boolean shouldEmit = false;

                        switch (outputType) {
                            case AGENT_MODEL_STREAMING -> {
                                if (outputMessage instanceof AssistantMessage assistantMessage) {
                                    if (assistantMessage.hasToolCalls()) {
                                        // 工具调用立即推送（不需要缓冲）
                                        eventData.put("messageType", "TOOL_CALL");
                                        List<Map<String, Object>> toolCalls = new ArrayList<>();
                                        for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                            Map<String, Object> toolCall = new HashMap<>();
                                            toolCall.put("id", tc.id());
                                            toolCall.put("type", "function");
                                            Map<String, String> function = new HashMap<>();
                                            function.put("name", tc.name());
                                            function.put("arguments", tc.arguments());
                                            toolCall.put("function", function);
                                            toolCalls.add(toolCall);
                                        }
                                        eventData.put("toolCalls", toolCalls);
                                        shouldEmit = true;
                                    } else {
                                        // 累积文本
                                        String text = assistantMessage.getText();
                                        if (text != null && !text.isEmpty()) {
                                            textBuffer.append(text);
                                        }
                                        
                                        // 累积思考内容
                                        if (assistantMessage.getMetadata() != null
                                                && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                            String reasoning = (String) assistantMessage.getMetadata().get("reasoningContent");
                                            if (reasoning != null && !reasoning.isEmpty()) {
                                                reasoningBuffer.append(reasoning);
                                            }
                                        }

                                        // 检查是否达到分片大小
                                        boolean textReady = textBuffer.length() >= CHUNK_SIZE;
                                        boolean reasoningReady = reasoningBuffer.length() >= CHUNK_SIZE;

                                        if (textReady || reasoningReady) {
                                            eventData.put("messageType", "ASSISTANT_STREAMING");
                                            if (textReady) {
                                                eventData.put("textContent", textBuffer.toString());
                                                textBuffer.setLength(0);
                                            }
                                            if (reasoningReady) {
                                                eventData.put("reasoningContent", reasoningBuffer.toString());
                                                reasoningBuffer.setLength(0);
                                            }
                                            shouldEmit = true;
                                        }
                                    }
                                }
                            }
                            case AGENT_MODEL_FINISHED -> {
                                // 完成时先推送剩余缓冲区内容，再发送完成信号
                                // 合并为一次发射避免 "Cannot emit more than one data" 错误
                                Map<String, Object> finishEvent = new HashMap<>();
                                finishEvent.put("messageType", "ASSISTANT_FINISHED");
                                finishEvent.put("timestamp", System.currentTimeMillis());
                                if (currentAgentName != null && !currentAgentName.isEmpty()) {
                                    finishEvent.put("agentName", currentAgentName);
                                }

                                // 先追加剩余缓冲区内容
                                if (textBuffer.length() > 0) {
                                    finishEvent.put("textContent", textBuffer.toString());
                                    textBuffer.setLength(0);
                                }
                                if (reasoningBuffer.length() > 0) {
                                    finishEvent.put("reasoningContent", reasoningBuffer.toString());
                                    reasoningBuffer.setLength(0);
                                }

                                // 补充最终消息的完整内容
                                if (outputMessage instanceof AssistantMessage assistantMessage) {
                                    String text = assistantMessage.getText();
                                    if (text != null && !text.isEmpty()) {
                                        finishEvent.put("textContent", text);
                                    }
                                    if (assistantMessage.getMetadata() != null
                                            && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                        finishEvent.put("reasoningContent",
                                                assistantMessage.getMetadata().get("reasoningContent"));
                                    }
                                }

                                try {
                                    String finishJson = objectMapper.writeValueAsString(finishEvent);
                                    ServerSentEvent.Builder<String> builder = ServerSentEvent.<String>builder().data(finishJson);
                                    // 专家模式下设置 SSE event 类型
                                    if (metadata != null && metadata.getExpertMode() != null) {
                                        builder.event("expert-mode-" + metadata.getExpertMode());
                                    }
                                    sink.next(builder.build());
                                } catch (Exception e) {
                                    log.error("序列化SSE完成事件失败", e);
                                }
                            }
                            case AGENT_TOOL_FINISHED -> {
                                if (outputMessage instanceof ToolResponseMessage trm) {
                                    eventData.put("messageType", "TOOL_RESULT");
                                    List<Map<String, Object>> toolResults = new ArrayList<>();
                                    for (ToolResponseMessage.ToolResponse resp : trm.getResponses()) {
                                        Map<String, Object> toolResult = new HashMap<>();
                                        toolResult.put("name", resp.name());
                                        toolResult.put("responseData", resp.responseData());
                                        toolResults.add(toolResult);
                                    }
                                    eventData.put("toolResults", toolResults);
                                    shouldEmit = true;
                                }
                            }
                            default -> shouldEmit = false;
                        }

                        if (shouldEmit) {
                            try {
                                String json = objectMapper.writeValueAsString(eventData);
                                sink.next(ServerSentEvent.<String>builder().data(json).build());
                            } catch (Exception e) {
                                log.error("序列化SSE事件数据失败", e);
                            }
                        }
                    });

        } catch (GraphRunnerException e) {
            log.error("智能体执行失败", e);
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }
}
