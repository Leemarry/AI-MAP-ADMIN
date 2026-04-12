package org.example.controller;


import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequestMapping("/map")
public class MapController {


    private final ReactAgent gaodeMcpAgent;
    private final ChatClient doubaoChatClientMcp;


    public MapController(@Qualifier("GaodeMcpAgent") ReactAgent gaodeMcpAgent,
                         @Qualifier("doubaoChatClientMcp") ChatClient doubaoChatClientMcp) {
        this.gaodeMcpAgent = gaodeMcpAgent;
        this.doubaoChatClientMcp = doubaoChatClientMcp;
    }

    @GetMapping("/syncmcp")
    public Flux<String> sync(@RequestParam(value = "message", required = false, defaultValue = "北京天气") String message,
                             @RequestParam(value = "threadId", required = false) String threadId) {
        if (threadId == null || threadId.isBlank()) {
            threadId = UUID.randomUUID().toString();
        }

        RunnableConfig runnableConfig = RunnableConfig.builder()
                .threadId(threadId)
                .build();



        try {
            return gaodeMcpAgent.stream(message).map(nodeOutput -> {
                if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                    OutputType outputType = streamingOutput.getOutputType();
                    if (OutputType.AGENT_MODEL_STREAMING.equals(outputType)) {
                        Message outputMessage = streamingOutput.message();
                        String text = streamingOutput.message().getText() ;
                        return text == null ? "" : text;
                    }
                }
                return "";
            });
//            Flux<String> stream = gaodeMcpAgent.stream(message, runnableConfig)
//                    .filter(nodeOutput -> {
//                        boolean isMessage = nodeOutput instanceof com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
//                        if (!isMessage) {
//
//                        }
//                        return isMessage;
//                    })
//                    .map(nodeOutput -> {
//                        try {
//                            com.alibaba.cloud.ai.graph.streaming.StreamingOutput<?> streamingOutput =
//                                    (com.alibaba.cloud.ai.graph.streaming.StreamingOutput<?>) nodeOutput;
//                            Object messageObj = streamingOutput.message();
//                            if (messageObj instanceof AssistantMessage) {
//                                return ((AssistantMessage) messageObj).getText();
//                            } else if (messageObj instanceof String) {
//                                return (String) messageObj;
//                            }
//                            return String.valueOf(messageObj);
//                        } catch (Exception e) {
//
//                            return "";
//                        }
//                    })
//                    .filter(text -> !text.isEmpty());
//            return stream.map(data ->   data + "\n\n");


        } catch (GraphRunnerException e) {
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }
}
