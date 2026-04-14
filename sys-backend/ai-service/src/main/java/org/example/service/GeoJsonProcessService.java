package org.example.service;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.map.GeoJsonProcessRequest;
import org.example.model.map.GeoJsonProcessResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class GeoJsonProcessService {

    private static final Logger log = LoggerFactory.getLogger(GeoJsonProcessService.class);

    private final ReactAgent geoJsonProcessAgent;
    private final ObjectMapper objectMapper;

    @Autowired
    public GeoJsonProcessService(@Qualifier("geoJsonProcessAgent") ReactAgent geoJsonProcessAgent) {
        this.geoJsonProcessAgent = geoJsonProcessAgent;
        this.objectMapper = new ObjectMapper();
    }

    private RunnableConfig createRunnableConfig() {
        return RunnableConfig.builder()
                .threadId(UUID.randomUUID().toString())
                .build();
    }

    public GeoJsonProcessResponse processGeoJson(GeoJsonProcessRequest request) throws GraphRunnerException {
        String input = buildInput(request);
        log.info("收到 GeoJSON 处理请求, mode: {}", request.getMode());

        Optional<OverAllState> result = geoJsonProcessAgent.invoke(input, createRunnableConfig());

        if (result.isPresent()) {
            OverAllState state = result.get();
            Optional<Object> processResultOpt = state.value("geojson_process_result");
            
            if (processResultOpt.isPresent()) {
                try {
                    Object resultObj = processResultOpt.get();
                    String jsonText;
                    
                    if (resultObj instanceof AssistantMessage assistantMessage) {
                        jsonText = assistantMessage.getText();
                    } else {
                        jsonText = resultObj.toString();
                    }
                    
                    log.info("geojson_process_result 原始文本: {}", jsonText);
                    GeoJsonProcessResponse response = objectMapper.readValue(jsonText, GeoJsonProcessResponse.class);
                    log.info("GeoJSON 处理成功, valid: {}", response.getValid());
                    return response;
                } catch (Exception e) {
                    log.error("解析 geojson_process_result 失败", e);
                }
            }
        }

        GeoJsonProcessResponse response = new GeoJsonProcessResponse();
        response.setValid(false);
        response.setMessage("处理失败，请稍后重试");
        return response;
    }

    private String buildInput(GeoJsonProcessRequest request) {
        return String.format("mode=%s\ndata=%s", request.getMode(), request.getData());
    }
}
