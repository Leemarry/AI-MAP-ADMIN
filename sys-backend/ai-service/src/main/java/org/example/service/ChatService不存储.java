package org.example.service;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ChatService不存储 {

    private static final Logger log = LoggerFactory.getLogger(ChatService不存储.class);

    private final ReactAgent chatAgent;

    @Autowired
    public ChatService不存储(@Qualifier("ChatAgent") ReactAgent chatAgent) {
        this.chatAgent = chatAgent;
    }


    public Flux<String> streamChat(String message, String threadId) {
        if (threadId == null || threadId.isBlank()) {
            threadId = UUID.randomUUID().toString();
            log.info("生成新的 threadId: {}", threadId);
        }

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId(threadId)
                .build();

        try {
            log.info("开始流式聊天, message: {}, threadId: {}", message, threadId);

            return chatAgent.stream(message, runnableConfig)
                    .map(nodeOutput -> {
                        if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                            OutputType outputType = streamingOutput.getOutputType();
                            Message outputMessage = streamingOutput.message();
                            if (outputMessage instanceof AssistantMessage) {
                                System.out.println("[模型输出111]: " + outputMessage.getText());
                                Map<String, Object> metadata = outputMessage.getMetadata();
                                if (metadata != null && metadata.get("reasoningContent") != null) {
                                    System.out.println("[有思考过程111]: " + metadata.get("reasoningContent"));
                                }

                            }


                            // ⭐ 获取原始 ChatResponse，包含思考内容
                            ChatResponse chatResponse = (ChatResponse) streamingOutput.getOriginData();
                            if (chatResponse != null && chatResponse.getResult() != null) {
                                var output = chatResponse.getResult().getOutput();

                                // 1. 获取思考内容 (Reasoning Content)
                                if (output.getMetadata() != null && output.getMetadata().get("reasoningContent") != null) {
                                    String reasoningContent = output.getMetadata().get("reasoningContent").toString();
                                    System.out.println("[思考过程]: " + reasoningContent);
                                }
                            }
                            return switch (outputType) {
                                case AGENT_MODEL_STREAMING -> {
                                   Message  messageObj = streamingOutput.message();
                                    if (messageObj instanceof AssistantMessage assistantMessage) {


                                        // 2. 获取工具调用
                                        if (assistantMessage.hasToolCalls()) {
                                            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
                                            for (AssistantMessage.ToolCall toolCall : toolCalls) {
                                                System.out.println("🔧 [调用工具] " + toolCall.name() + " -> " + toolCall.arguments());
                                            }
                                        }
                                    }

                                    // 模型思考中（思考过程）
                                    String text = outputMessage != null ? outputMessage.getText() : "";
                                    System.out.print("[实时打印]"+text);  // 实时打印
                                    yield text != null ? text : "";
                                }
                                case AGENT_MODEL_FINISHED -> {
                                    // 模型输出完成
                                    String text = outputMessage != null ? outputMessage.getText() : "";
                                    System.out.println("\n[模型输出完成]: " + text);
                                    yield text != null ? text : "";
                                }
                                case AGENT_TOOL_STREAMING -> {
                                    // 工具调用中
                                    if (outputMessage instanceof ToolResponseMessage trm) {
                                        String toolInfo = "[工具调用中]: " + trm.getResponses();
                                        System.out.println(toolInfo);
                                        yield toolInfo;
                                    }
                                    yield "";
                                }
                                case AGENT_TOOL_FINISHED -> {

                                    // 工具调用完成
                                    if (outputMessage instanceof ToolResponseMessage trm) {
                                        // 获取第一个工具响应（Spring AI 通常只有一个）
                                        System.out.println(trm.getResponses());
                                        var toolResponse = trm.getResponses().get(0);
                                        // ✅ 获取工具名称
                                        String toolName = toolResponse.name();
                                        // 工具返回的数据
                                        String toolResult = toolResponse.responseData();

                                        // 拼接成清晰的提示文本
                                        String toolInfo = "[工具调用完成]: 调用工具 → " + toolName;
                                        System.out.println(toolInfo);
                                        yield toolInfo;
                                    }
                                    yield "";
                                }
                                case AGENT_HOOK_STREAMING -> {
                                    System.out.println("[Hook 执行中]");
                                    yield "[Hook 执行中]";
                                }
                                case AGENT_HOOK_FINISHED -> {
                                    System.out.println("[Hook 执行完成]");
                                    yield "[Hook 执行完成]";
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
                        }
                        return "";  // 非 StreamingOutput 返回空字符串
                    })
                    .filter(text -> !text.isEmpty());  // 过滤掉空字符串（如果你不想返回空消息）

        } catch (GraphRunnerException e) {
            log.error("智能体执行失败", e);
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }
}
