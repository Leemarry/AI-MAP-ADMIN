package org.example.controller;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import java.util.UUID;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource(name = "kimiChatClient")
    private  ChatClient  kimiChatClient;
    @Resource(name = "doubaoChatClientMcp")
    private  ChatClient doubaoChatClientMcp;

    @GetMapping("/mcp")
    public Flux<String> doubaoSync(@RequestParam(value = "message", required = false, defaultValue = "上海天气") String message) {
        return doubaoChatClientMcp.prompt()
                .user(message)
                .stream()
                .content();
    }


}

