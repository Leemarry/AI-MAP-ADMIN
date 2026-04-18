package org.example.controller;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.example.common.Result;
import org.example.model.map.ChatMapRequest;
import org.example.model.map.ChatMapResponse;
import org.example.model.map.GeoJsonProcessRequest;
import org.example.model.map.GeoJsonProcessResponse;
import org.example.service.GeoJsonProcessService;
import org.example.service.MapAgentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final MapAgentService mapAgentService;
    private final GeoJsonProcessService geoJsonProcessService;

    public MapController(@Qualifier("GaodeMcpAgent") ReactAgent gaodeMcpAgent,
            @Qualifier("doubaoChatClientMcp") ChatClient doubaoChatClientMcp,
            MapAgentService mapAgentService,
            GeoJsonProcessService geoJsonProcessService) {
        this.gaodeMcpAgent = gaodeMcpAgent;
        this.doubaoChatClientMcp = doubaoChatClientMcp;
        this.mapAgentService = mapAgentService;
        this.geoJsonProcessService = geoJsonProcessService;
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
            return gaodeMcpAgent.stream(message, runnableConfig).map(nodeOutput -> {
                if (nodeOutput instanceof StreamingOutput<?> streamingOutput) {
                    OutputType outputType = streamingOutput.getOutputType();
                    if (OutputType.AGENT_MODEL_STREAMING.equals(outputType)) {
                        Message outputMessage = streamingOutput.message();
                        String text = streamingOutput.message().getText();
                        return text == null ? "" : text;
                    }
                }
                return "";
            });                                                                                                                                                                                                                                                                                                                                                 

        } catch (GraphRunnerException e) {
            throw new RuntimeException("智能体执行失败: " + e.getMessage(), e);
        }
    }

    @PostMapping("/chat")
    public Result<ChatMapResponse> chat(@RequestBody ChatMapRequest request) {
        try {
            ChatMapResponse response = mapAgentService.processChat(request.getQuery());
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("处理失败: " + e.getMessage());
        }
    }

    @PostMapping("/geojson/process")
    public Result<GeoJsonProcessResponse> processGeoJson(@RequestBody GeoJsonProcessRequest request) {
        try {
            GeoJsonProcessResponse response = geoJsonProcessService.processGeoJson(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("处理失败: " + e.getMessage());
        }
    }
}
