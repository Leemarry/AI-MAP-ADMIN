package org.example.hook;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.hook.HookPosition;
import com.alibaba.cloud.ai.graph.agent.hook.HookPositions;
import com.alibaba.cloud.ai.graph.agent.hook.messages.AgentCommand;
import com.alibaba.cloud.ai.graph.agent.hook.messages.MessagesModelHook;
import com.alibaba.cloud.ai.graph.agent.hook.messages.UpdatePolicy;
import org.springframework.ai.chat.messages.Message;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义 Memory Hook
 * 实现消息修剪策略：
 * - 保留第一条消息（系统提示/初始对话）
 * - 保留最后消息
 * - 中间的旧消息全部丢掉
 * - 最多保留 5 条消息
 * 
 * 参考官方文档：https://java2ai.com/docs/frameworks/agent-framework/tutorials/memory
 */
@HookPositions({HookPosition.BEFORE_MODEL, HookPosition.AFTER_MODEL})
public class MemoryTrimmingHook extends MessagesModelHook {

    private static final int MAX_MESSAGES = 5;

    @Override
    public String getName() {
        return "memory_trimming_hook";
    }

    @Override
    public AgentCommand beforeModel(List<Message> previousMessages, RunnableConfig config) {
        System.out.println("========================================");
        System.out.println("[BEFORE_MODEL] MemoryTrimmingHook");
        System.out.println("Current message count: " + previousMessages.size());
        System.out.println("========================================");

        return trimMessages(previousMessages);
    }

    @Override
    public AgentCommand afterModel(List<Message> previousMessages, RunnableConfig config) {
        System.out.println("========================================");
        System.out.println("[AFTER_MODEL] MemoryTrimmingHook");
        System.out.println("Current message count: " + previousMessages.size());
        System.out.println("========================================");

        return trimMessages(previousMessages);
    }

    private AgentCommand trimMessages(List<Message> previousMessages) {
        if (previousMessages.size() <= MAX_MESSAGES) {
            System.out.println("Message count <= MAX_MESSAGES (" + MAX_MESSAGES + "), no trimming needed");
            return new AgentCommand(previousMessages);
        }

        System.out.println("Message count (" + previousMessages.size() + ") exceeds MAX_MESSAGES (" + MAX_MESSAGES + "), trimming...");

        int keepLastCount = MAX_MESSAGES - 1;

        List<Message> trimmedMessages = new ArrayList<>();

        if (!previousMessages.isEmpty()) {
            trimmedMessages.add(previousMessages.get(0));
            System.out.println("  - Kept first message (index 0)");
        }

        int startIndex = previousMessages.size() - keepLastCount;
        if (startIndex > 0 && startIndex < previousMessages.size()) {
            List<Message> recentMessages = previousMessages.subList(startIndex, previousMessages.size());
            trimmedMessages.addAll(recentMessages);
            System.out.println("  - Kept last " + keepLastCount + " messages (index " + startIndex + " to " + (previousMessages.size() - 1) + ")");
        }

        System.out.println("Trimmed message count: " + trimmedMessages.size());
        System.out.println("========================================");

        return new AgentCommand(trimmedMessages, UpdatePolicy.REPLACE);
    }
}
