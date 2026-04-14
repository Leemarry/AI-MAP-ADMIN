//package org.example.controller;
//
//import com.alibaba.cloud.ai.graph.RunnableConfig;
//import com.alibaba.cloud.ai.graph.agent.ReactAgent;
//import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.chat.messages.AssistantMessage;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Flux;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/agent")
//public class AgentController {
//
//    private final ReactAgent myAgent;
//    private final ChatClient doubaoChatClientMcp;
//
//    public AgentController(@Qualifier("myAgent") ReactAgent myAgent,
//                           @Qualifier("doubaoChatClientMcp") ChatClient doubaoChatClientMcp) {
//        this.myAgent = myAgent;
//        this.doubaoChatClientMcp = doubaoChatClientMcp;
//    }
//
//    @GetMapping("/mcp")
//    public Flux<String> doubaoSync(@RequestParam(value = "message", required = false, defaultValue = "上海天气") String message) {
//        return doubaoChatClientMcp.prompt()
//                .user(message)
//                .stream()
//                .content();
//    }
//
//    @GetMapping("/sync")
//    public String sync(@RequestParam(value = "message", required = false, defaultValue = "你好") String message,
//                       @RequestParam(value = "threadId", required = false) String threadId) {
//        if (threadId == null || threadId.isBlank()) {
//            threadId = UUID.randomUUID().toString();
//        }
//
//        RunnableConfig runnableConfig = RunnableConfig.builder()
//                .threadId(threadId)
//                .build();
//
//        try {
//            AssistantMessage response = myAgent.call(message, runnableConfig);
//            return response.getText();
//        } catch (GraphRunnerException e) {
//            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
//        }
//    }
//}
