package org.example.controller;

import org.example.model.chat.ChatRequest;
import org.example.service.ChatService;
import org.example.service.RagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * 聊天控制器
 * 提供流式聊天接口，Content-Type 为 text/event-stream，返回标准 SSE 格式
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;
    private final RagService ragService;

    @Autowired
    public ChatController(ChatService chatService, RagService ragService) {
        this.chatService = chatService;
        this.ragService = ragService;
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

    /**
     * RAG 问答接口（GET 请求，适合测试）
     *
     * @param question 用户问题 http://localhost:7799/ai/chat/rag?question=A0001是什么错误码
     * @return 问答结果
     */
    @GetMapping(value = "/rag")
    public Map<String, Object> ragAsk(@RequestParam String question) {
        String answer = ragService.askQuestion(question);
        return Map.of(
                "question", question,
                "answer", answer
        );
    }

    /**
     * RAG 流式问答接口（SSE 输出）
     *
     * @param question 用户问题 http://localhost:7799/ai/chat/rag/stream?question=A0001是什么错误码
     * @return SSE 流
     */
    @GetMapping(value = "/rag/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> ragStreamAsk(@RequestParam String question) {
        return ragService.streamAskQuestion(question)
                .map(text -> ServerSentEvent.<String>builder()
                        .event("message")
                        .data(text)
                        .build());
    }

    // v1/upload 接口 用于文件上传  支持多个文件上传
}
