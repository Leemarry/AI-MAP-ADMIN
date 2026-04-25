// 项目代码 - 已修正版本
package org.example.service;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.example.factory.DynamicAgentFactory;
import org.example.model.chat.ChatMetadata;
import org.example.model.chat.ChatRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ReactAgent chatAgent;
    private final ChatHistoryStorageService historyStorage;
    private final DynamicAgentFactory dynamicAgentFactory;

    @Autowired
    public ChatService(
            @Qualifier("ChatAgent") ReactAgent chatAgent,
            ChatHistoryStorageService historyStorage,
            DynamicAgentFactory dynamicAgentFactory) {
        this.chatAgent = chatAgent;
        this.historyStorage = historyStorage;
        this.dynamicAgentFactory = dynamicAgentFactory;
    }

    public Flux<String> streamChat(ChatRequest request) {
        String message = request.getMessage();
        String threadId = request.getThreadId();
        ChatMetadata metadata = request.getMetadata();

        boolean needDynamic = metadata != null && metadata.hasAnyEnabled();
        ReactAgent agentToUse = needDynamic ? dynamicAgentFactory.createAgent(metadata) : chatAgent;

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

                            Message outputMessage = streamingOutput.message();
                            if (outputMessage instanceof AssistantMessage assistantMessage) {
                                if (assistantMessage.hasToolCalls()) {
                                    for (AssistantMessage.ToolCall tc : assistantMessage.getToolCalls()) {
                                        log.info("🔧 [调用工具] {} -> {}", tc.name(), tc.arguments());
                                    }
                                }
                                if (assistantMessage.getMetadata() != null
                                        && assistantMessage.getMetadata().containsKey("reasoningContent")) {
                                    log.info("💭 [思考内容]: {}", assistantMessage.getMetadata().get("reasoningContent"));
                                }
                            } else if (outputMessage instanceof ToolResponseMessage trm) {
                                for (ToolResponseMessage.ToolResponse resp : trm.getResponses()) {
                                    log.info("🔧 [工具返回] {} -> {}", resp.name(), resp.responseData());
                                }
                            }
                        }
                    })
                    .map(nodeOutput -> {
                        if (!(nodeOutput instanceof StreamingOutput<?> streamingOutput)) {
                            return "";
                        }

                        OutputType outputType = streamingOutput.getOutputType();
                        Message outputMessage = streamingOutput.message();

                        return switch (outputType) {
                            case AGENT_MODEL_STREAMING -> {
                                String text = outputMessage != null ? outputMessage.getText() : "";
                                if (text != null && !text.isEmpty()) {
                                    System.out.print(text);
                                }
                                yield text != null ? text : "";
                            }
                            case AGENT_MODEL_FINISHED -> {
                                String text = outputMessage != null ? outputMessage.getText() : "";
                                System.out.println("\n[模型输出完成]: " + text);
                                yield text != null ? text : "";
                            }
                            case AGENT_TOOL_STREAMING -> {
                                if (outputMessage instanceof ToolResponseMessage trm) {
                                    String toolInfo = "[工具调用中]: " + trm.getResponses();
                                    System.out.println(toolInfo);
                                    yield toolInfo;
                                }
                                yield "";
                            }
                            case AGENT_TOOL_FINISHED -> {
                                if (outputMessage instanceof ToolResponseMessage trm) {
                                    StringBuilder sb = new StringBuilder("[工具调用完成]: ");
                                    for (ToolResponseMessage.ToolResponse response : trm.getResponses()) {
                                        sb.append("工具: ").append(response.name())
                                                .append(", 结果: ").append(response.responseData());
                                    }
                                    System.out.println(sb);
                                    yield sb.toString();
                                }
                                yield "";
                            }
                            case AGENT_HOOK_STREAMING -> {
                                System.out.println("[Skill Hook 执行中]");
                                yield "[Skill Hook 执行中]";
                            }
                            case AGENT_HOOK_FINISHED -> {
                                System.out.println("[Skill Hook 执行完成]");
                                yield "[Skill Hook 执行完成]";
                            }
                            case GRAPH_NODE_STREAMING -> {
                                String text = outputMessage != null ? outputMessage.getText() : "";
                                System.out.println("[节点输出]: " + text);
                                yield text != null ? text : "";
                            }
                            case GRAPH_NODE_FINISHED -> {
                                System.out.println("[节点完成]");
                                yield "[节点完成]";
                            }
                        };
                    })
                    .filter(text -> !text.isEmpty());

        } catch (GraphRunnerException e) {
            log.error("智能体执行失败", e);
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }
}
