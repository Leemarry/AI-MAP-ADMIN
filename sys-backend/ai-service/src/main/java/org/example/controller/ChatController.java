package org.example.controller;

import org.example.model.chat.ChatRequest;
import org.example.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 聊天控制器
 * 提供流式聊天接口，Content-Type 为 text/event-stream，返回标准 SSE 格式
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * 流式聊天接口
     * 返回 Flux<ServerSentEvent<String>>，每个 event 的 data 字段为 JSON 字符串
     * JSON 格式: {"messageType": "ASSISTANT_STREAMING|ASSISTANT_FINISHED|TOOL_CALL|TOOL_RESULT", "textContent": "...", "reasoningContent": "...", "toolCalls": [...], "toolResults": [...], "timestamp": 123456}
     *
     * @param request 聊天请求，包含 message、threadId、metadata
     * @return SSE 流
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamChat(@RequestBody ChatRequest request) {
        return chatService.streamChatChunked(request);
    }


    // v1/upload 接口 用于文件上传  支持多个文件上传
}
