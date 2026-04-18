package org.example.controller;/*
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


import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.serializer.StateSerializer;
import com.alibaba.cloud.ai.graph.serializer.plain_text.jackson.SpringAIJacksonStateSerializer;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/debug/redis")
public class RedisDebugController {

    private static final String CHECKPOINT_PREFIX = "graph:checkpoint:content:";
    private static final String THREAD_META_PREFIX = "graph:thread:meta:";
    private static final String THREAD_REVERSE_PREFIX = "graph:thread:reverse:";
    private static final String LOCK_PREFIX = "graph:checkpoint:lock:";

    private static final String FIELD_THREAD_ID = "thread_id";
    private static final String FIELD_IS_RELEASED = "is_released";
    private static final String FIELD_THREAD_NAME = "thread_name";

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 直接通过 threadId 获取所有数据（核心接口）
     *
     * Redis 存储结构：
     * - graph:checkpoint:content:{threadId} - 存储 Checkpoint 列表（Base64编码的Java对象）
     * - graph:thread:meta:{threadName} - 存储线程元数据（thread_id, is_released, thread_name）
     * - graph:thread:reverse:{threadId} - 反向索引（threadName -> threadId）
     */
    @GetMapping("/by-thread-id/{threadId}")
    public Map<String, Object> getAllDataByThreadId(@PathVariable String threadId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threadId", threadId);
        result.put("timestamp", new Date());

        try {
            // 1. 获取 checkpoint 数据
            String checkpointKey = CHECKPOINT_PREFIX + threadId;
            result.put("checkpointKey", checkpointKey);
            RBucket<String> bucket = redissonClient.getBucket(checkpointKey);
            String content = bucket.get();

            if (content != null && !content.isEmpty()) {
                result.put("checkpointExists", true);
                result.put("checkpointContentLength", content.length());
                result.put("checkpointContentPreview", content.length() > 100
                        ? content.substring(0, 100) + "..." : content);

                List<Map<String, Object>> checkpointList = parseCheckpoints(content);
                result.put("checkpointCount", checkpointList.size());
                result.put("checkpoints", checkpointList);

                List<Map<String, Object>> allMessages = new ArrayList<>();
                for (Map<String, Object> cp : checkpointList) {
                    Map<String, Object> state = (Map<String, Object>) cp.get("state");
                    if (state != null && state.containsKey("messages")) {
                        Object messagesObj = state.get("messages");
                        if (messagesObj instanceof List<?> messages) {
                            for (Object msg : messages) {
                                allMessages.add(parseMessage(msg));
                            }
                        }
                    }
                }
                result.put("messages", allMessages);
                result.put("totalMessageCount", allMessages.size());
            } else {
                result.put("checkpointExists", false);
            }

            // 2. 通过 reverse 获取 threadName
            String reverseKey = THREAD_REVERSE_PREFIX + threadId;
            result.put("reverseKey", reverseKey);
            RMap<String, String> reverse = redissonClient.getMap(reverseKey);
            String threadName = reverse.get(FIELD_THREAD_NAME);
            result.put("threadName", threadName);

            // 3. 如果有 threadName，获取 meta 数据
            if (threadName != null) {
                String metaKey = THREAD_META_PREFIX + threadName;
                result.put("metaKey", metaKey);
                RMap<String, String> meta = redissonClient.getMap(metaKey);
                Map<String, String> metaData = new LinkedHashMap<>();
                metaData.put("thread_id", meta.get(FIELD_THREAD_ID));
                metaData.put("is_released", meta.get(FIELD_IS_RELEASED));
                metaData.put("thread_name", meta.get(FIELD_THREAD_NAME));
                result.put("metaData", metaData);
            }

        } catch (Exception e) {
            result.put("error", e.getMessage());
            result.put("stackTrace", Arrays.toString(e.getStackTrace()));
        }

        return result;
    }

    /**
     * 直接通过 threadId 获取 checkpoints（已解析）
     */
    @GetMapping("/checkpoints/{threadId}")
    public Map<String, Object> getCheckpointsByThreadId(@PathVariable String threadId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threadId", threadId);

        try {
            String checkpointKey = CHECKPOINT_PREFIX + threadId;
            result.put("checkpointKey", checkpointKey);

            RBucket<String> bucket = redissonClient.getBucket(checkpointKey);
            String content = bucket.get();

            if (content == null || content.isEmpty()) {
                result.put("checkpointExists", false);
                return result;
            }

            result.put("checkpointExists", true);
            result.put("contentLength", content.length());

            List<Map<String, Object>> checkpointList = parseCheckpoints(content);
            result.put("checkpointCount", checkpointList.size());
            result.put("checkpoints", checkpointList);

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 直接通过 threadId 获取消息列表
     */
    @GetMapping("/messages/{threadId}")
    public Map<String, Object> getMessagesByThreadId(@PathVariable String threadId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threadId", threadId);

        try {
            String checkpointKey = CHECKPOINT_PREFIX + threadId;
            RBucket<String> bucket = redissonClient.getBucket(checkpointKey);
            String content = bucket.get();

            if (content == null || content.isEmpty()) {
                result.put("checkpointExists", false);
                return result;
            }

            List<Map<String, Object>> checkpointList = parseCheckpoints(content);
            List<Map<String, Object>> allMessages = new ArrayList<>();

            for (Map<String, Object> cp : checkpointList) {
                Map<String, Object> state = (Map<String, Object>) cp.get("state");
                if (state != null && state.containsKey("messages")) {
                    Object messagesObj = state.get("messages");
                    if (messagesObj instanceof List<?> messages) {
                        for (Object msg : messages) {
                            allMessages.add(parseMessage(msg));
                        }
                    }
                }
            }

            result.put("messages", allMessages);
            result.put("messageCount", allMessages.size());

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 通过 threadName 获取（原有接口）
     */
    @GetMapping("/by-thread-name/{threadName}")
    public Map<String, Object> getAllDataByThreadName(@PathVariable String threadName) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threadName", threadName);

        try {
            String threadId = getThreadIdByThreadName(threadName);
            result.put("threadId", threadId);

            if (threadId == null) {
                result.put("error", "Thread not found or released");
                return result;
            }

            return getAllDataByThreadId(threadId);

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }

    /**
     * 获取所有 Redis Keys
     */
//    @GetMapping("/keys")
//    public Map<String, Object> getAllKeys() {
//        Map<String, Object> result = new LinkedHashMap<>();
//
//        try {
//            Set<String> checkpointKeys = redissonClient.findBuckets(CHECKPOINT_PREFIX + "*")
//                    .keySet().stream().collect(Collectors.toSet());
//            Set<String> metaKeys = redissonClient.findMaps(THREAD_META_PREFIX + "*")
//                    .keySet().stream().collect(Collectors.toSet());
//            Set<String> reverseKeys = redissonClient.findMaps(THREAD_REVERSE_PREFIX + "*")
//                    .keySet().stream().collect(Collectors.toSet());
//
//            result.put("checkpointKeys", checkpointKeys);
//            result.put("checkpointCount", checkpointKeys.size());
//            result.put("metaKeys", metaKeys);
//            result.put("metaCount", metaKeys.size());
//            result.put("reverseKeys", reverseKeys);
//            result.put("reverseCount", reverseKeys.size());
//        } catch (Exception e) {
//            result.put("error", e.getMessage());
//        }
//
//        return result;
//    }

    /**
     * 解析 Base64 编码的 Checkpoints
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseCheckpoints(String base64Content) throws Exception {
        List<Map<String, Object>> checkpointList = new ArrayList<>();

        byte[] bytes = Base64.getDecoder().decode(base64Content);
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bais)) {

            int size = ois.readInt();
            for (int i = 0; i < size; i++) {
                Map<String, Object> cpMap = new LinkedHashMap<>();

                String id = ois.readUTF();
                cpMap.put("id", id);

                String nodeId = readNullableUTF(ois);
                cpMap.put("nodeId", nodeId);

                String nextNodeId = readNullableUTF(ois);
                cpMap.put("nextNodeId", nextNodeId);

                StateSerializer serializer = new SpringAIJacksonStateSerializer(OverAllState::new);
                OverAllState state = (OverAllState) serializer.read(ois);
                cpMap.put("state", parseState(state.data()));

                checkpointList.add(cpMap);
            }
        }

        return checkpointList;
    }

    private String readNullableUTF(ObjectInputStream ois) throws Exception {
        if (ois.readBoolean()) {
            return ois.readUTF();
        }
        return null;
    }

    private Map<String, Object> parseState(Map<String, Object> state) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (state == null) return result;

        for (Map.Entry<String, Object> entry : state.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof List<?> list) {
                result.put(key, list.stream()
                        .map(this::parseMessage)
                        .collect(Collectors.toList()));
            } else if (value instanceof Message msg) {
                result.put(key, parseMessage(msg));
            } else {
                result.put(key, value);
            }
        }
        return result;
    }

    private Map<String, Object> parseMessage(Object msg) {
        Map<String, Object> result = new LinkedHashMap<>();

        if (msg instanceof UserMessage userMsg) {
            result.put("type", "UserMessage");
            result.put("text", userMsg.getText());
            result.put("metadata", userMsg.getMetadata());
        } else if (msg instanceof AssistantMessage assistantMsg) {
            result.put("type", "AssistantMessage");
            result.put("text", assistantMsg.getText());
            if (assistantMsg.hasToolCalls()) {
                result.put("toolCalls", assistantMsg.getToolCalls().stream()
                        .map(tc -> {
                            Map<String, Object> tcMap = new LinkedHashMap<>();
                            tcMap.put("id", tc.id());
                            tcMap.put("name", tc.name());
                            tcMap.put("arguments", tc.arguments());
                            return tcMap;
                        })
                        .collect(Collectors.toList()));
            }
            result.put("metadata", assistantMsg.getMetadata());
        } else if (msg instanceof SystemMessage systemMsg) {
            result.put("type", "SystemMessage");
            result.put("text", systemMsg.getText());
        } else if (msg instanceof ToolResponseMessage toolMsg) {
            result.put("type", "ToolResponseMessage");
            result.put("responses", toolMsg.getResponses());
            result.put("metadata", toolMsg.getMetadata());
        } else {
            result.put("type", msg.getClass().getName());
            result.put("raw", msg.toString());
        }

        return result;
    }

    private String getThreadIdByThreadName(String threadName) {
        String metaKey = THREAD_META_PREFIX + threadName;
        RMap<String, String> meta = redissonClient.getMap(metaKey);
        String threadId = meta.get(FIELD_THREAD_ID);
        String isReleased = meta.get(FIELD_IS_RELEASED);

        if (threadId == null || "true".equals(isReleased)) {
            return null;
        }
        return threadId;
    }
}