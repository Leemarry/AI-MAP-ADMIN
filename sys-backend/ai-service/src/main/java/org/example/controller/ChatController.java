package org.example.controller;

import org.example.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/stream")
    public Flux<String> streamChat(
            @RequestParam(value = "message", required = false, defaultValue = "你好") String message,
            @RequestParam(value = "threadId", required = false) String threadId) {
        return chatService.streamChat(message, threadId);
    }
}
