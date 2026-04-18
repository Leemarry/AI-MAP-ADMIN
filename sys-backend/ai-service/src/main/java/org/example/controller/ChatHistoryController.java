package org.example.controller;

/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.checkpoint.Checkpoint;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatHistoryController {

    private final RedisSaver redisSaver;

    @Autowired
    public ChatHistoryController(@Qualifier("chatRedissonClient") RedissonClient redissonClient) {
        this.redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .stateSerializer(StateGraph.DEFAULT_JACKSON_SERIALIZER)
                .build();
    }

    @GetMapping("/history/{threadId}")
    public ResponseEntity<Map<String, Object>> getChatHistory(@PathVariable("threadId") String threadId) {
        try {
            RunnableConfig config = RunnableConfig.builder()
                    .threadId(threadId)
                    .build();

            Collection<Checkpoint> checkpoints = redisSaver.list(config);

            if (checkpoints.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "threadId", threadId,
                        "messages", Collections.emptyList(),
                        "checkpointCount", 0
                ));
            }

            List<Map<String, Object>> messages = new ArrayList<>();

            // 只取最新的第一个 Checkpoint，因为 RedisSaver 使用 LinkedList，push 到头部，最新的在第一个
            // 源码位置：RedisSaver.java:305 - checkpoints.push(checkpoint)
            Checkpoint latestCheckpoint = checkpoints.iterator().next();

            Map<String, Object> state = latestCheckpoint.getState();
            if (state != null && state.containsKey("messages")) {
                Object messagesObj = state.get("messages");
                if (messagesObj instanceof List) {
                    List<?> messageList = (List<?>) messagesObj;
                    for (Object msgObj : messageList) {
                        if (msgObj instanceof Message) {
                            Message msg = (Message) msgObj;
                            Map<String, Object> messageData = new HashMap<>();
                            messageData.put("type", msg.getMessageType());
                            messageData.put("content", msg.getText());
                            messages.add(messageData);
                        } else if (msgObj instanceof Map) {
                            messages.add((Map<String, Object>) msgObj);
                        }
                    }
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("messages", messages);
            result.put("checkpointCount", checkpoints.size());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve chat history");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/checkpoints/{threadId}")
    public ResponseEntity<Map<String, Object>> getCheckpoints(@PathVariable("threadId") String threadId) {
        try {
            RunnableConfig config = RunnableConfig.builder()
                    .threadId(threadId)
                    .build();

            Collection<Checkpoint> checkpoints = redisSaver.list(config);

            List<Map<String, Object>> checkpointData = checkpoints.stream()
                    .map(checkpoint -> {
                        Map<String, Object> cp = new HashMap<>();
                        cp.put("id", checkpoint.getId());
                        cp.put("nodeId", checkpoint.getNodeId());
                        cp.put("nextNodeId", checkpoint.getNextNodeId());
                        cp.put("state", checkpoint.getState());
                        return cp;
                    })
                    .collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);
            result.put("checkpoints", checkpointData);
            result.put("count", checkpoints.size());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve checkpoints");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

}