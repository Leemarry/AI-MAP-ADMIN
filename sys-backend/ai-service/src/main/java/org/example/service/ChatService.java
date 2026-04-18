package org.example.service;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ReactAgent chatAgent;

    @Autowired
    public ChatService(@Qualifier("ChatAgent") ReactAgent chatAgent) {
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
            return chatAgent.stream(message, runnableConfig).map(nodeOutput -> {
                if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                    OutputType outputType = streamingOutput.getOutputType();
                    if (OutputType.AGENT_MODEL_STREAMING.equals(outputType)) {
                        Message outputMessage = streamingOutput.message();
                        String text = streamingOutput.message().getText();
                        System.out.println( text);
                        return text == null ? "" : text;
                    }
                }
                return "";
            });

        } catch (GraphRunnerException e) {
            log.error("智能体执行失败", e);
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }
}
