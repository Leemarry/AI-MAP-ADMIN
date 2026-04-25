package org.example.service;

import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.enums.MessageType;
import org.redisson.api.RBucket;
import org.redisson.api.RKeys;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ChatHistoryStorageService {

    private static final String CHAT_HISTORY_PREFIX = "chat:history:";
    private static final String THREAD_INDEX_PREFIX = "chat:thread:index:";

    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public ChatHistoryStorageService(
            @Qualifier("chatRedissonClient") RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 核心入口：接收流式输出并智能存储
     *
     * 流式输出的生命周期：
     * 1. AGENT_MODEL_STREAMING  → 模型正在生成回复（每个 chunk 调用一次，需叠加）
     * 2. AGENT_MODEL_FINISHED   → 模型生成完成（最终数据，含 finishReason、toolCalls）
     * 3. AGENT_TOOL_STREAMING   → 工具正在执行（可选）
     * 4. AGENT_TOOL_FINISHED    → 工具执行完成（独立消息）
     *
     * @param nodeOutput 流式输出节点
     * @param threadId   会话线程ID
     */
    public void saveNodeOutput(NodeOutput nodeOutput, String threadId) {
        if (!(nodeOutput instanceof StreamingOutput<?> streamingOutput)) {
            log.debug("[存储跳过] nodeOutput 不是 StreamingOutput 类型, threadId={}", threadId);
            return;
        }

        OutputType outputType = streamingOutput.getOutputType();
        Message message = streamingOutput.message();

        if (message == null) {
            log.debug("[存储跳过] message 为 null, threadId={}, outputType={}", threadId, outputType);
            return;
        }

        log.debug("[存储入口] threadId={}, outputType={}, messageType={}", threadId, outputType, message.getMessageType());

        String historyKey = CHAT_HISTORY_PREFIX + threadId;
        RList<String> messageList = redissonClient.getList(historyKey);

        if (outputType == OutputType.AGENT_MODEL_STREAMING) {
            if (message instanceof AssistantMessage assistantMessage) {
                appendAssistantMessageStreaming(messageList, assistantMessage, threadId);
            } else if (message instanceof UserMessage userMessage) {
                appendUserMessageStreaming(messageList, userMessage, threadId);
            }
        } else if (outputType == OutputType.AGENT_MODEL_FINISHED) {
            if (message instanceof AssistantMessage assistantMessage) {
                saveAssistantMessageFinal(messageList, assistantMessage, threadId);
            }
        } else if (outputType == OutputType.AGENT_TOOL_STREAMING || outputType == OutputType.AGENT_TOOL_FINISHED) {
            if (message instanceof ToolResponseMessage trm) {
                saveToolResponseMessageFinal(messageList, trm, threadId);
            }
        } else {
            log.debug("[存储跳过] 未处理的 outputType: {}, threadId={}", outputType, threadId);
        }
    }

    /**
     * 流式追加 Assistant 消息（叠加模式）
     *
     * 核心逻辑：
     * - 如果 Redis 中最后一条是 ASSISTANT 类型 → 追加 textContent 和 reasoningContent
     * - 否则 → 创建新的 ASSISTANT 记录
     *
     * @param messageList       Redis 中的消息列表
     * @param assistantMessage  当前流式 chunk 的 Assistant 消息
     * @param threadId          线程ID
     */
    private void appendAssistantMessageStreaming(RList<String> messageList, AssistantMessage assistantMessage, String threadId) {
        try {
            String textContent = assistantMessage.getText();
            Map<String, Object> metadata = assistantMessage.getMetadata();
            String reasoningContent = metadata != null ? (String) metadata.get("reasoningContent") : null;

            // 如果当前 chunk 没有有效内容，直接跳过（避免空记录）
            if ((textContent == null || textContent.isEmpty()) && (reasoningContent == null || reasoningContent.isEmpty())) {
                log.trace("[流式追加] 跳过空 chunk, threadId={}", threadId);
                return;
            }

            log.debug("[流式追加] textContent长度={}, reasoningContent长度={}, threadId={}",
                    textContent != null ? textContent.length() : 0,
                    reasoningContent != null ? reasoningContent.length() : 0,
                    threadId);

            int lastIndex = messageList.size() - 1;
            if (lastIndex >= 0) {
                String lastJson = messageList.get(lastIndex);
                ChatMessageRecord lastRecord = objectMapper.readValue(lastJson, ChatMessageRecord.class);

                // 如果最后一条已经是 ASSISTANT 类型 → 执行叠加
                if (MessageType.ASSISTANT.equals(lastRecord.getMessageType())) {
                    log.debug("[流式追加] 找到已有 ASSISTANT 记录，开始叠加, index={}", lastIndex);

                    if (textContent != null && !textContent.isEmpty()) {
                        String existingText = lastRecord.getTextContent();
                        lastRecord.setTextContent((existingText != null ? existingText : "") + textContent);
                        log.trace("[流式追加] textContent 叠加后长度={}", lastRecord.getTextContent().length());
                    }

                    if (reasoningContent != null && !reasoningContent.isEmpty()) {
                        Object existingReasoning = lastRecord.getMetadata().get("reasoningContent");
                        lastRecord.putMetadata("reasoningContent",
                                (existingReasoning != null ? existingReasoning.toString() : "") + reasoningContent);
                        log.trace("[流式追加] reasoningContent 叠加后长度={}",
                                lastRecord.getMetadata().get("reasoningContent").toString().length());
                    }

                    messageList.set(lastIndex, objectMapper.writeValueAsString(lastRecord));
                    log.debug("[流式追加] 叠加完成, threadId={}", threadId);
                    return;
                }
            }

            // 首次 chunk 或最后一条不是 ASSISTANT → 创建新记录
            log.debug("[流式追加] 创建新 ASSISTANT 记录, threadId={}", threadId);
            ChatMessageRecord record = new ChatMessageRecord();
            record.setMessageType(MessageType.ASSISTANT);
            record.setTextContent(textContent != null ? textContent : "");
            if (reasoningContent != null && !reasoningContent.isEmpty()) {
                record.putMetadata("reasoningContent", reasoningContent);
            }
            record.putMetadata("messageType", "ASSISTANT");
            record.setTimestamp(System.currentTimeMillis());
            messageList.add(objectMapper.writeValueAsString(record));
            log.debug("[流式追加] 新记录已添加, threadId={}", threadId);

        } catch (JsonProcessingException e) {
            log.error("[流式追加] 序列化失败, threadId={}", threadId, e);
        }
    }

    /**
     * 流式追加 User 消息（防重复）
     *
     * @param messageList  Redis 中的消息列表
     * @param userMessage  用户消息
     * @param threadId     线程ID
     */
    private void appendUserMessageStreaming(RList<String> messageList, UserMessage userMessage, String threadId) {
        try {
            int lastIndex = messageList.size() - 1;
            if (lastIndex >= 0) {
                String lastJson = messageList.get(lastIndex);
                ChatMessageRecord lastRecord = objectMapper.readValue(lastJson, ChatMessageRecord.class);
                if (MessageType.USER.equals(lastRecord.getMessageType())) {
                    log.debug("[用户消息] 已有 USER 记录，跳过重复, threadId={}", threadId);
                    return;
                }
            }
            log.debug("[用户消息] 保存新 USER 记录, threadId={}", threadId);
            saveUserMessage(userMessage, messageList);
        } catch (JsonProcessingException e) {
            log.error("[用户消息] 处理失败, threadId={}", threadId, e);
        }
    }

    /**
     * 保存最终的 Assistant 消息（合并流式数据）
     *
     * ⚠️ 核心问题：
     * 流式阶段（AGENT_MODEL_STREAMING）时，reasoningContent 逐 chunk 累积在 lastRecord 中。
     * 但最终阶段（AGENT_MODEL_FINISHED）时，final AssistantMessage 的 metadata 中 reasoningContent
     * 可能为空字符串 ""（取决于 LLM provider 的实现）。
     *
     * 官方 NodeExecutor.java 的 mergeMetadataWithReasoningContent 只在 streaming 阶段做聚合，
     * final 消息的 metadata 可能不包含完整的 reasoningContent。
     *
     * 解决：保护 reasoningContent 不被 final 的空值覆盖。
     *
     * @param messageList       Redis 中的消息列表
     * @param assistantMessage  最终的 Assistant 消息
     * @param threadId          线程ID
     */
    private void saveAssistantMessageFinal(RList<String> messageList, AssistantMessage assistantMessage, String threadId) {
        try {
            log.debug("[最终保存] 开始保存最终 ASSISTANT 消息, threadId={}", threadId);

            int lastIndex = messageList.size() - 1;
            String textContent = assistantMessage.getText();
            Map<String, Object> metadata = assistantMessage.getMetadata();

            if (lastIndex >= 0) {
                String lastJson = messageList.get(lastIndex);
                ChatMessageRecord lastRecord = objectMapper.readValue(lastJson, ChatMessageRecord.class);

                if (MessageType.ASSISTANT.equals(lastRecord.getMessageType())) {
                    log.debug("[最终保存] 更新已有 ASSISTANT 记录, index={}", lastIndex);

                    // 1. 保护 reasoningContent：如果 final metadata 中为空，则保留流式阶段积累的值
                    Object existingReasoningContent = lastRecord.getMetadata().get("reasoningContent");
                    String existingReasoningStr = existingReasoningContent != null ? existingReasoningContent.toString() : "";
                    log.debug("[最终保存] 流式阶段积累的 reasoningContent 长度: {}", existingReasoningStr.length());

                    if (textContent != null && !textContent.isEmpty()) {
                        lastRecord.setTextContent(textContent);
                    }

                    if (metadata != null) {
                        for (Map.Entry<String, Object> entry : metadata.entrySet()) {
                            String key = entry.getKey();
                            Object value = entry.getValue();
                            // 跳过空值的 reasoningContent，防止覆盖流式阶段积累的数据
                            if ("reasoningContent".equals(key) && (value == null || value.toString().isEmpty())) {
                                log.debug("[最终保存] 跳过空 reasoningContent，保留流式积累值");
                                continue;
                            }
                            lastRecord.putMetadata(key, value);
                        }
                    }
                    lastRecord.putMetadata("messageType", "ASSISTANT");

                    if (assistantMessage.hasToolCalls()) {
                        List<ChatMessageRecord.ToolCall> toolCalls = new ArrayList<>();
                        for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                            toolCalls.add(new ChatMessageRecord.ToolCall(tc.id(), "function", tc.name(), tc.arguments()));
                        }
                        lastRecord.setToolCalls(toolCalls);
                        if (!lastRecord.getMetadata().containsKey("finishReason")) {
                            lastRecord.putMetadata("finishReason", "TOOL_CALLS");
                        }
                        log.debug("[最终保存] 包含 {} 个工具调用", toolCalls.size());
                    } else {
                        if (!lastRecord.getMetadata().containsKey("finishReason")) {
                            lastRecord.putMetadata("finishReason", "STOP");
                        }
                        log.debug("[最终保存] finishReason=STOP");
                    }

                    // 验证 reasoningContent 是否保留
                    Object finalReasoning = lastRecord.getMetadata().get("reasoningContent");
                    if (finalReasoning != null && !finalReasoning.toString().isEmpty()) {
                        log.debug("[最终保存] reasoningContent 已保留，长度: {}", finalReasoning.toString().length());
                    } else if (!existingReasoningStr.isEmpty()) {
                        log.warn("[最终保存] 警告：reasoningContent 丢失！原有长度={}", existingReasoningStr.length());
                    }

                    messageList.set(lastIndex, objectMapper.writeValueAsString(lastRecord));
                    updateThreadIndexFromList(messageList);
                    log.debug("[最终保存] 更新完成, threadId={}", threadId);
                    return;
                }
            }

            log.debug("[最终保存] 创建新 ASSISTANT 记录, threadId={}", threadId);
            ChatMessageRecord record = new ChatMessageRecord();
            record.setMessageType(MessageType.ASSISTANT);
            record.setTextContent(textContent != null ? textContent : "");
            if (metadata != null) {
                for (Map.Entry<String, Object> entry : metadata.entrySet()) {
                    record.putMetadata(entry.getKey(), entry.getValue());
                }
            }
            record.putMetadata("messageType", "ASSISTANT");

            if (assistantMessage.hasToolCalls()) {
                List<ChatMessageRecord.ToolCall> toolCalls = new ArrayList<>();
                for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                    toolCalls.add(new ChatMessageRecord.ToolCall(tc.id(), "function", tc.name(), tc.arguments()));
                }
                record.setToolCalls(toolCalls);
                record.putMetadata("finishReason", "TOOL_CALLS");
            } else {
                record.putMetadata("finishReason", "STOP");
            }
            record.setTimestamp(System.currentTimeMillis());
            messageList.add(objectMapper.writeValueAsString(record));
            updateThreadIndexFromList(messageList);
            log.debug("[最终保存] 新记录已添加, threadId={}", threadId);

        } catch (JsonProcessingException e) {
            log.error("[最终保存] 序列化失败, threadId={}", threadId, e);
        }
    }

    /**
     * 保存工具响应消息（独立消息，不叠加）
     *
     * @param messageList Redis 中的消息列表
     * @param trm         工具响应消息
     * @param threadId    线程ID
     */
    private void saveToolResponseMessageFinal(RList<String> messageList, ToolResponseMessage trm, String threadId) {
        try {
            log.debug("[工具响应] 保存 TOOL 消息, threadId={}, 响应数量={}", threadId, trm.getResponses().size());

            ChatMessageRecord record = new ChatMessageRecord();
            record.setMessageType(MessageType.TOOL);
            record.putMetadata("messageType", "TOOL");

            List<ChatMessageRecord.ToolResponse> responses = new ArrayList<>();
            for (ToolResponseMessage.ToolResponse response : trm.getResponses()) {
                ChatMessageRecord.ToolResponse toolResponse = new ChatMessageRecord.ToolResponse();
                toolResponse.setName(response.name());
                toolResponse.setResponseData(response.responseData() != null ? response.responseData().toString() : "");
                responses.add(toolResponse);
            }
            record.setResponses(responses);
            record.setTimestamp(System.currentTimeMillis());
            messageList.add(objectMapper.writeValueAsString(record));
            updateThreadIndexFromList(messageList);
            log.debug("[工具响应] 保存完成, threadId={}", threadId);

        } catch (JsonProcessingException e) {
            log.error("[工具响应] 序列化失败, threadId={}", threadId, e);
        }
    }

    /**
     * 保存用户消息（公开方法，供 ChatService 直接调用）
     *
     * @param userMessage 用户消息
     * @param threadId    线程ID
     */
    public void saveUserMessage(UserMessage userMessage, String threadId) {
        String historyKey = CHAT_HISTORY_PREFIX + threadId;
        RList<String> messageList = redissonClient.getList(historyKey);
        saveUserMessage(userMessage, messageList);
    }

    private void saveUserMessage(UserMessage userMessage, RList<String> messageList) {
        try {
            ChatMessageRecord record = new ChatMessageRecord();
            record.setMessageType(MessageType.USER);
            record.setTextContent(userMessage.getText());
            record.putMetadata("messageType", "USER");
            record.setTimestamp(System.currentTimeMillis());
            messageList.add(objectMapper.writeValueAsString(record));
            updateThreadIndexFromList(messageList);
        } catch (JsonProcessingException e) {
            log.error("[用户消息] 序列化失败", e);
        }
    }

    /**
     * 获取指定线程的完整聊天历史
     *
     * @param threadId 线程ID
     * @return 消息记录列表（按时间正序）
     */
    public List<ChatMessageRecord> getChatHistory(String threadId) {
        String historyKey = CHAT_HISTORY_PREFIX + threadId;
        RList<String> messageList = redissonClient.getList(historyKey);
        List<ChatMessageRecord> records = new ArrayList<>();
        for (String json : messageList) {
            try {
                ChatMessageRecord record = objectMapper.readValue(json, ChatMessageRecord.class);
                records.add(record);
            } catch (JsonProcessingException e) {
                log.error("[获取历史] 反序列化失败: {}", json, e);
            }
        }
        log.debug("[获取历史] threadId={}, 记录数={}", threadId, records.size());
        return records;
    }

    /**
     * 获取所有线程ID列表
     *
     * @return 线程ID列表（按时间倒序）
     */
    public List<String> getAllThreadIds() {
        RKeys keys = redissonClient.getKeys();
        Iterable<String> keyIterable = keys.getKeysByPattern(THREAD_INDEX_PREFIX + "*");
        List<String> threadIds = new ArrayList<>();
        for (String key : keyIterable) {
            if (key.startsWith(THREAD_INDEX_PREFIX)) {
                threadIds.add(key.substring(THREAD_INDEX_PREFIX.length()));
            }
        }
        threadIds.sort(Comparator.reverseOrder());
        log.debug("[获取线程列表] 总数={}", threadIds.size());
        return threadIds;
    }

    /**
     * 获取线程摘要信息
     *
     * @param threadId 线程ID
     * @return 包含消息数、首条/末条时间、最后回复预览、是否有思考内容的摘要
     */
    public Map<String, Object> getThreadSummary(String threadId) {
        List<ChatMessageRecord> history = getChatHistory(threadId);
        Map<String, Object> summary = new HashMap<>();
        summary.put("threadId", threadId);
        summary.put("messageCount", history.size());

        if (!history.isEmpty()) {
            summary.put("firstMessageTime", history.get(0).getTimestamp());
            summary.put("lastMessageTime", history.get(history.size() - 1).getTimestamp());

            ChatMessageRecord lastAssistant = null;
            for (int i = history.size() - 1; i >= 0; i--) {
                ChatMessageRecord record = history.get(i);
                if (MessageType.ASSISTANT.equals(record.getMessageType())) {
                    lastAssistant = record;
                    break;
                }
            }

            if (lastAssistant != null) {
                String content = lastAssistant.getTextContent();
                summary.put("lastReplyPreview", content != null && content.length() > 100
                        ? content.substring(0, 100) + "..." : content);
                Object reasoning = lastAssistant.getMetadata().get("reasoningContent");
                summary.put("hasReasoningContent", reasoning != null && !reasoning.toString().isEmpty());
            }
        }
        return summary;
    }

    /**
     * 清空指定线程的所有历史记录
     *
     * @param threadId 线程ID
     */
    public void clearHistory(String threadId) {
        redissonClient.getBucket(CHAT_HISTORY_PREFIX + threadId).delete();
        redissonClient.getBucket(THREAD_INDEX_PREFIX + threadId).delete();
        log.info("[清空历史] threadId={}", threadId);
    }

    /**
     * 更新线程索引（通用方法，无需 threadId 参数）
     */
    private void updateThreadIndexFromList(RList<String> messageList) {
        String indexKey = THREAD_INDEX_PREFIX;
        RBucket<String> bucket = redissonClient.getBucket(indexKey);
        if (!bucket.isExists()) {
            bucket.set(Instant.now().toString());
        }
    }

    /**
     * 更新线程索引（按 threadId）
     */
    private void updateThreadIndex(String threadId) {
        String indexKey = THREAD_INDEX_PREFIX + threadId;
        RBucket<String> bucket = redissonClient.getBucket(indexKey);
        if (!bucket.isExists()) {
            bucket.set(Instant.now().toString());
        }
    }
}
