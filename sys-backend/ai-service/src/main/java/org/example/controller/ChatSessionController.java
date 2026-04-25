package org.example.controller;

import org.example.common.Result;
import org.example.model.ChatSession;
import org.example.service.ChatHistoryStorageService;
import org.example.service.ChatMessageRecord;
import org.example.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 聊天会话控制器（AI服务）
 * 提供会话的增删改查、置顶等功能
 * 内部通过 Feign 远程调用 sys-service，同时提供降级机制
 */
@RestController
@RequestMapping("/chat-sessions")
public class ChatSessionController {
    private final ChatSessionService chatSessionService;
    private final ChatHistoryStorageService historyStorage;

    @Autowired
    public ChatSessionController(ChatSessionService chatSessionService, ChatHistoryStorageService historyStorage) {
        this.chatSessionService = chatSessionService;
        this.historyStorage = historyStorage;
    }

    /**
     * 获取所有会话列表
     *
     * @return 会话列表
     */
    @GetMapping
    public Result<List<ChatSession>> getAllSessions() {
        List<ChatSession> sessions = chatSessionService.getAllSessions();
        return Result.success(sessions);
    }

    /**
     * 根据ID获取会话
     *
     * @param id 会话ID
     * @return 会话对象，不存在则返回错误
     */
    @GetMapping("/{id}")
    public Result<ChatSession> getSessionById(@PathVariable String id) {
        ChatSession session = chatSessionService.getSessionById(id);
        if (session == null) {
            return Result.error("会话不存在");
        }
        return Result.success(session);
    }

    /**
     * 创建新会话
     *
     * @param request 创建请求，包含会话名称（可选）
     * @return 新建的会话对象
     */
    @PostMapping
    public Result<ChatSession> createSession(@RequestBody Map<String, Object> request) {
        String name = (String) request.getOrDefault("name", "新对话");
        Long id = request.get("id") != null ? Long.valueOf(request.get("id").toString()) : null;
        ChatSession session = chatSessionService.createSession(name, id);
        return Result.success(session);
    }

    /**
     * 更新会话名称
     *
     * @param id 会话ID
     * @param request 更新请求，包含新名称
     * @return 更新后的会话对象
     */
    @PutMapping("/{id}/name")
    public Result<ChatSession> updateSessionName(@PathVariable String id, @RequestBody Map<String, String> request) {
        String newName = request.get("name");
        if (newName == null || newName.trim().isEmpty()) {
            return Result.error("会话名称不能为空");
        }
        ChatSession session = chatSessionService.updateSessionName(id, newName);
        if (session == null) {
            return Result.error("会话不存在");
        }
        return Result.success(session);
    }

    /**
     * 删除会话
     *
     * @param id 会话ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Map<String, Boolean>> deleteSession(@PathVariable String id) {
        boolean success = chatSessionService.deleteSession(id);
        if (!success) {
            return Result.error("删除失败，会话不存在");
        }
        return Result.success(Map.of("success", success));
    }

    /**
     * 切换会话置顶状态
     * 如果已置顶则取消置顶，否则设置置顶
     *
     * @param id 会话ID
     * @return 更新后的会话对象
     */
    @PutMapping("/{id}/toggle-pin")
    public Result<ChatSession> togglePin(@PathVariable String id) {
        ChatSession session = chatSessionService.togglePin(id);
        if (session == null) {
            return Result.error("会话不存在");
        }
        return Result.success(session);
    }

    /**
     * 获取新的会话ID（雪花ID）
     *
     * @return 雪花ID
     */
    @GetMapping("/new-thread-id")
    public Result<Long> getNewThreadId() {
        Long threadId = chatSessionService.getNewThreadId();
        return Result.success(threadId);
    }

    /**
     * 获取指定会话的聊天历史记录（统一格式接口）
     * 返回结构与流式输出 SSE JSON 一致，前端可复用同一套渲染逻辑
     *
     * @param threadId 会话ID
     * @return 聊天历史记录，包含消息列表
     */
    @GetMapping("/history/{threadId}")
    public Result<Map<String, Object>> getChatHistory(@PathVariable("threadId") String threadId) {
        try {
            List<ChatMessageRecord> records = historyStorage.getChatHistory(threadId);

            if (records.isEmpty()) {
                return Result.success(Map.of(
                        "threadId", threadId,
                        "messages", Collections.emptyList(),
                        "messageCount", 0
                ));
            }

            // 将每条 ChatMessageRecord 转换为 Map，与 SSE JSON 格式对齐
            List<Map<String, Object>> messages = records.stream()
                    .map(this::convertRecordToMap)
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("messages", messages);
            result.put("messageCount", messages.size());

            // 统计包含思考内容的消息数量
            long reasoningCount = records.stream()
                    .filter(r -> r.getMetadata() != null
                            && r.getMetadata().get("reasoningContent") != null
                            && !r.getMetadata().get("reasoningContent").toString().isEmpty())
                    .count();
            result.put("reasoningContentCount", reasoningCount);

            return Result.success(result);

        } catch (Exception e) {
            return Result.error("获取聊天记录失败: " + e.getMessage());
        }
    }

    /**
     * 将 ChatMessageRecord 转换为 Map 结构
     * 转换后的字段与 SSE 流式输出的 JSON 格式保持一致
     *
     * 字段映射关系：
     * - messageType: 消息类型（USER/ASSISTANT/TOOL）
     * - textContent: 文本内容
     * - reasoningContent: 思考内容（从 metadata 提取到顶层）
     * - toolCalls: 工具调用列表
     * - toolResults: 工具结果列表（从 responses 转换）
     * - metadata: 除 reasoningContent 外的其他元数据
     *
     * @param record 聊天消息记录
     * @return 转换后的 Map
     */
    private Map<String, Object> convertRecordToMap(ChatMessageRecord record) {
        Map<String, Object> data = new HashMap<>();
        data.put("messageType", record.getMessageType() != null ? record.getMessageType().name() : null);
        data.put("textContent", record.getTextContent());
        data.put("timestamp", record.getTimestamp());

        // 从 metadata 中提取 reasoningContent 到顶层
        if (record.getMetadata() != null && record.getMetadata().containsKey("reasoningContent")) {
            Object reasoning = record.getMetadata().get("reasoningContent");
            if (reasoning != null && !reasoning.toString().isEmpty()) {
                data.put("reasoningContent", reasoning.toString());
            }
        }

        // metadata 中排除 reasoningContent，避免重复
        Map<String, Object> filteredMetadata = new HashMap<>();
        if (record.getMetadata() != null) {
            for (Map.Entry<String, Object> entry : record.getMetadata().entrySet()) {
                if (!"reasoningContent".equals(entry.getKey())) {
                    filteredMetadata.put(entry.getKey(), entry.getValue());
                }
            }
        }
        if (!filteredMetadata.isEmpty()) {
            data.put("metadata", filteredMetadata);
        }

        // 工具调用
        if (record.getToolCalls() != null && !record.getToolCalls().isEmpty()) {
            data.put("toolCalls", record.getToolCalls());
        }

        // 工具结果（从 responses 转换，字段名改为 toolResults 与 SSE 格式一致）
        if (record.getResponses() != null && !record.getResponses().isEmpty()) {
            List<Map<String, Object>> toolResults = new ArrayList<>();
            for (ChatMessageRecord.ToolResponse resp : record.getResponses()) {
                Map<String, Object> tr = new HashMap<>();
                tr.put("name", resp.getName());
                tr.put("responseData", resp.getResponseData());
                toolResults.add(tr);
            }
            data.put("toolResults", toolResults);
        }

        // 媒体内容
        if (record.getMedia() != null && !record.getMedia().isEmpty()) {
            data.put("media", record.getMedia());
        }

        return data;
    }

}
