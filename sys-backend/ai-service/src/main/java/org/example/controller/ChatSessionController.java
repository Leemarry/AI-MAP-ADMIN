package org.example.controller;

import org.example.common.Result;
import org.example.model.ChatSession;
import org.example.service.ChatHistoryStorageService;
import org.example.service.ChatMessageRecord;
import org.example.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 聊天会话控制器（AI服务）
 * 提供会话的增删改查、顶置等功能
 * 内部通过 Feign 远程调用 sys-service，同时提供降级机制
 */
@RestController
@RequestMapping("/chat-sessions")
public class ChatSessionController {
    private final ChatSessionService chatSessionService;
    private final ChatHistoryStorageService historyStorage;

    @Autowired
    public ChatSessionController(ChatSessionService chatSessionService,ChatHistoryStorageService historyStorage) {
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
     * 切换会话顶置状态
     * 如果已顶置则取消顶置，否则设置顶置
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
     * 获取指定会话的聊天历史记录
     *
     * @param threadId 会话ID
     * @return 聊天历史记录，包含消息列表
     */
    @GetMapping("/{threadId}/history")
    public Result<Map<String, Object>> getChatHistory(@PathVariable("threadId") String threadId) {
        Map<String, Object> history = chatSessionService.getChatHistory(threadId);
        if (history == null) {
            return Result.error("获取聊天记录失败");
        }
        getChatHistory2(threadId);
        return Result.success(history);
    }


    @GetMapping("/history/{threadId}")
    public ResponseEntity<Map<String, Object>> getChatHistory2(@PathVariable("threadId") String threadId) {
        try {
            List<ChatMessageRecord> records = historyStorage.getChatHistory(threadId);

            if (records.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "threadId", threadId,
                        "messages", Collections.emptyList(),
                        "messageCount", 0
                ));
            }

            List<Map<String, Object>> messages = records.stream()
                    .map(this::convertRecordToMap)
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("messages", messages);
            result.put("messageCount", messages.size());

            long reasoningCount = records.stream()
                    .filter(r -> r.getMetadata() != null
                            && r.getMetadata().get("reasoningContent") != null
                            && !r.getMetadata().get("reasoningContent").toString().isEmpty())
                    .count();
            result.put("reasoningContentCount", reasoningCount);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve chat history");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    private Map<String, Object> convertRecordToMap(ChatMessageRecord record) {
        Map<String, Object> data = new HashMap<>();
        data.put("messageType", record.getMessageType() != null ? record.getMessageType().name() : null);
        data.put("textContent", record.getTextContent());
        data.put("metadata", record.getMetadata());
        data.put("timestamp", record.getTimestamp());

        if (record.getToolCalls() != null && !record.getToolCalls().isEmpty()) {
            data.put("toolCalls", record.getToolCalls());
        }

        if (record.getResponses() != null && !record.getResponses().isEmpty()) {
            data.put("responses", record.getResponses());
        }

        if (record.getMedia() != null && !record.getMedia().isEmpty()) {
            data.put("media", record.getMedia());
        }

        return data;
    }

}
