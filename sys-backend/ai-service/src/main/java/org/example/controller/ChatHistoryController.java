package org.example.controller;

import org.example.enums.MessageType;
import org.example.service.ChatHistoryStorageService;
import org.example.service.ChatMessageRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatHistoryController {

    private final ChatHistoryStorageService historyStorage;

    @Autowired
    public ChatHistoryController(ChatHistoryStorageService historyStorage) {
        this.historyStorage = historyStorage;
    }

    @GetMapping("/history/{threadId}")
    public ResponseEntity<Map<String, Object>> getChatHistory(@PathVariable("threadId") String threadId) {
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

    @GetMapping("/threads")
    public ResponseEntity<Map<String, Object>> getAllThreads() {
        try {
            List<String> threadIds = historyStorage.getAllThreadIds();

            List<Map<String, Object>> summaries = threadIds.stream()
                    .map(historyStorage::getThreadSummary)
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("threads", summaries);
            result.put("totalCount", summaries.size());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve thread list");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @DeleteMapping("/history/{threadId}")
    public ResponseEntity<Map<String, Object>> deleteHistory(@PathVariable("threadId") String threadId) {
        try {
            historyStorage.clearHistory(threadId);

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("deleted", true);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to delete chat history");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/checkpoints/{threadId}")
    public ResponseEntity<Map<String, Object>> getCheckpoints(@PathVariable("threadId") String threadId) {
        try {
            List<ChatMessageRecord> records = historyStorage.getChatHistory(threadId);

            List<Map<String, Object>> checkpointData = new ArrayList<>();
            for (int i = 0; i < records.size(); i++) {
                checkpointData.add(convertRecordToMap(records.get(i)));
            }

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("checkpoints", checkpointData);
            result.put("count", checkpointData.size());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve checkpoints");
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
