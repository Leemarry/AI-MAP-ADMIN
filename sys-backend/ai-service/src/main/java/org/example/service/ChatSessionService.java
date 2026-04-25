package org.example.service;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.checkpoint.Checkpoint;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import org.example.common.Result;
import org.example.dto.ChatSessionCreateRequest;
import org.example.dto.ChatSessionUpdateNameRequest;
import org.example.enums.ChatSessionTypeEnum;
import org.example.feign.SysServiceClient;
import org.example.model.ChatSession;
import org.example.utils.LogUtils;
import org.example.vo.ChatSessionVO;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ai-service聊天会话服务
 * 通过Feign远程调用sys-service，提供降级机制
 */
@Service
public class ChatSessionService {

    @Autowired
    private SysServiceClient sysServiceClient;

    @Autowired
    @Qualifier("chatRedissonClient")
    private RedissonClient redissonClient;

    /**
     * RedisSaver实例，用于存储和检索聊天历史
     */
    private RedisSaver redisSaver;

    /**
     * 默认用户ID
     */
    private static final Long DEFAULT_USER_ID = 12L;

    /**
     * 获取RedisSaver实例（延迟初始化）
     */
    private RedisSaver getRedisSaver() {
        if (redisSaver == null) {
            redisSaver = RedisSaver.builder()
                    .redisson(redissonClient)
                    .stateSerializer(StateGraph.DEFAULT_JACKSON_SERIALIZER)
                    .build();
        }
        return redisSaver;
    }

    /**
     * 获取所有会话列表
     * 优先从sys-service获取，失败则返回降级数据
     *
     * @return 会话列表
     */
    public List<ChatSession> getAllSessions() {
        try {
            Result<List<ChatSessionVO>> result = sysServiceClient.getSessionsByUserId(
                DEFAULT_USER_ID,
                ChatSessionTypeEnum.DAILY_CHAT.getCode()
            );
            if (result != null && result.isSuccess() && result.getData() != null) {
                return convertToChatSessions(result.getData());
            }
            return new ArrayList<>();
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "获取会话列表失败: " + e.getMessage());
            return getFallbackSessions();
        }
    }

    /**
     * 根据ID获取会话
     *
     * @param id 会话ID
     * @return 会话对象，不存在则返回null
     */
    public ChatSession getSessionById(String id) {
        List<ChatSession> sessions = getAllSessions();
        return sessions.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * 创建新会话
     * 优先调用sys-service，失败则返回降级数据
     *
     * @param name 会话名称
     * @param id 会话ID（雪花ID）
     * @return 新建的会话对象
     */
    public ChatSession createSession(String name, Long id) {
        try {
            ChatSessionCreateRequest request = new ChatSessionCreateRequest();
            request.setId(id);
            request.setUserId(DEFAULT_USER_ID);
            request.setSessionName(name != null ? name : "新对话");
            request.setSessionType(ChatSessionTypeEnum.DAILY_CHAT.getCode());

            Result<Map<String, Object>> result = sysServiceClient.createSession(request);
            if (result != null && result.isSuccess() && result.getData() != null) {
                Map<String, Object> data = result.getData();
                ChatSession session = new ChatSession();
                session.setId(String.valueOf(data.get("id")));
                session.setName(String.valueOf(data.get("sessionName")));
                session.setPinned(false);
                session.setCreatedAt(LocalDateTime.now());
                return session;
            }
            return createFallbackSession(name);
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "创建会话失败: " + e.getMessage());
            return createFallbackSession(name);
        }
    }

    /**
     * 更新会话名称
     *
     * @param id 会话ID
     * @param newName 新名称
     * @return 更新后的会话对象
     */
    public ChatSession updateSessionName(String id, String newName) {
        try {
            ChatSessionUpdateNameRequest request = new ChatSessionUpdateNameRequest();
            request.setId(Long.valueOf(id));
            request.setSessionName(newName);

            Result<ChatSessionVO> result = sysServiceClient.updateSessionName(request);
            if (result != null && result.isSuccess() && result.getData() != null) {
                return convertToChatSession(result.getData());
            }
            return null;
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "更新会话名称失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 删除会话
     *
     * @param id 会话ID
     * @return 是否成功
     */
    public boolean deleteSession(String id) {
        try {
            Result<Void> result = sysServiceClient.deleteSession(Long.valueOf(id));
            return result != null && result.isSuccess();
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "删除会话失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 切换会话顶置状态
     *
     * @param id 会话ID
     * @return 更新后的会话对象
     */
    public ChatSession togglePin(String id) {
        try {
            Result<ChatSessionVO> result = sysServiceClient.togglePin(Long.valueOf(id));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return convertToChatSession(result.getData());
            }
            return null;
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "切换顶置失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 获取新的会话ID（雪花ID）
     * 优先调用sys-service，失败则返回降级ID
     *
     * @return 雪花ID
     */
    public Long getNewThreadId() {
        try {
            Result<Long> result = sysServiceClient.getNewThreadId();
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            return generateFallbackThreadId();
        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "获取新会话ID失败: " + e.getMessage());
            return generateFallbackThreadId();
        }
    }

    /**
     * 生成降级会话ID
     * 当sys-service不可用时使用
     *
     * @return 降级雪花ID
     */
    private Long generateFallbackThreadId() {
        return System.currentTimeMillis() + new Random().nextInt(10000);
    }

    /**
     * 获取指定会话的聊天历史记录
     * 从Redis中检索聊天记录
     *
     * @param threadId 会话ID
     * @return 聊天历史记录，包含消息列表
     */
    public Map<String, Object> getChatHistory(String threadId) {
        try {
            RunnableConfig config = RunnableConfig.builder()
                    .threadId(threadId)
                    .build();

            Collection<Checkpoint> checkpoints = getRedisSaver().list(config);

            Map<String, Object> result = new HashMap<>();
            result.put("threadId", threadId);

            if (checkpoints == null || checkpoints.isEmpty()) {
                result.put("messages", Collections.emptyList());
                result.put("checkpointCount", 0);
                return result;
            }

            // 只取最新的第一个 Checkpoint，因为 RedisSaver 使用 LinkedList，push 到头部，最新的在第一个
            // 源码位置：RedisSaver.java:305 - checkpoints.push(checkpoint)
            Checkpoint latestCheckpoint = checkpoints.iterator().next();

            List<Map<String, Object>> messages = new ArrayList<>();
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
                            if (msg instanceof AssistantMessage assistantMsg) {
                                Map<String, Object> metadata = assistantMsg.getMetadata();
                                if (metadata != null && metadata.containsKey("reasoningContent")) {
                                    messageData.put("reasoningContent", metadata.get("reasoningContent"));
                                }
                            }
                            messages.add(messageData);
                        } else if (msgObj instanceof Map) {
                            messages.add((Map<String, Object>) msgObj);
                        }
                    }
                }
            }

            result.put("messages", messages);
            result.put("checkpointCount", checkpoints.size());

            return result;

        } catch (Exception e) {
            LogUtils.error(ChatSessionService.class, "获取聊天历史失败: " + e.getMessage());
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("threadId", threadId);
            errorResult.put("messages", Collections.emptyList());
            errorResult.put("checkpointCount", 0);
            errorResult.put("error", e.getMessage());
            return errorResult;
        }
    }

    /**
     * 将VO列表转换为ChatSession列表
     *
     * @param vos VO列表
     * @return ChatSession列表
     */
    private List<ChatSession> convertToChatSessions(List<ChatSessionVO> vos) {
        return vos.stream()
                .map(this::convertToChatSession)
                .collect(Collectors.toList());
    }

    /**
     * 将VO转换为ChatSession
     *
     * @param vo VO对象
     * @return ChatSession对象
     */
    private ChatSession convertToChatSession(ChatSessionVO vo) {
        ChatSession session = new ChatSession();
        session.setId(String.valueOf(vo.getId()));
        session.setName(vo.getSessionName());
        session.setPinned(vo.getIsPinned() != null && vo.getIsPinned() == 1);
        session.setCreatedAt(vo.getCreatedAt());
        return session;
    }

    /**
     * 获取降级会话列表
     * 当sys-service不可用时返回默认数据
     *
     * @return 降级会话列表
     */
    private List<ChatSession> getFallbackSessions() {
        List<ChatSession> fallback = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        fallback.add(createFallbackSessionObj("用户表SQL修改版", true, now.minusHours(1)));
        fallback.add(createFallbackSessionObj("阿里云百炼Java SDK接入文档", true, now.minusHours(2)));
        fallback.add(createFallbackSessionObj("Spring AI Alibaba Agent短期规划", false, now.minusDays(1)));

        return fallback;
    }

    /**
     * 创建降级会话
     *
     * @param name 会话名称
     * @return 降级会话对象
     */
    private ChatSession createFallbackSession(String name) {
        return createFallbackSessionObj(name, false, LocalDateTime.now());
    }

    /**
     * 创建降级会话对象
     *
     * @param name 会话名称
     * @param isPinned 是否顶置
     * @param createdAt 创建时间
     * @return 会话对象
     */
    private ChatSession createFallbackSessionObj(String name, boolean isPinned, LocalDateTime createdAt) {
        String id = UUID.randomUUID().toString();
        return new ChatSession(id, name, isPinned, createdAt);
    }
}
