package org.example.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.example.enums.MessageType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatMessageRecord {

    private MessageType messageType;
    private String textContent;
    private List<ToolCall> toolCalls;
    private Map<String, Object> metadata;
    private List<MediaContent> media;
    private List<ToolResponse> responses;
    private long timestamp;

    public ChatMessageRecord() {
        this.metadata = new HashMap<>();
        this.media = new ArrayList<>();
    }

    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }

    public String getTextContent() { return textContent; }
    public void setTextContent(String textContent) { this.textContent = textContent; }

    public List<ToolCall> getToolCalls() { return toolCalls; }
    public void setToolCalls(List<ToolCall> toolCalls) { this.toolCalls = toolCalls; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public void putMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new HashMap<>();
        }
        this.metadata.put(key, value);
    }

    public List<MediaContent> getMedia() { return media; }
    public void setMedia(List<MediaContent> media) { this.media = media; }

    public List<ToolResponse> getResponses() { return responses; }
    public void setResponses(List<ToolResponse> responses) { this.responses = responses; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public static class ToolCall {
        private String id;
        private String type;
        private FunctionCall function;

        public ToolCall() {}

        public ToolCall(String id, String type, String name, String arguments) {
            this.id = id;
            this.type = type;
            this.function = new FunctionCall(name, arguments);
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public FunctionCall getFunction() { return function; }
        public void setFunction(FunctionCall function) { this.function = function; }
    }

    public static class FunctionCall {
        private String name;
        private String arguments;

        public FunctionCall() {}

        public FunctionCall(String name, String arguments) {
            this.name = name;
            this.arguments = arguments;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getArguments() { return arguments; }
        public void setArguments(String arguments) { this.arguments = arguments; }
    }

    public static class MediaContent {
        private String url;
        private String mimeType;

        public MediaContent() {}

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        public String getMimeType() { return mimeType; }
        public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    }

    public static class ToolResponse {
        private String id;
        private String name;
        private String responseData;

        public ToolResponse() {}

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getResponseData() { return responseData; }
        public void setResponseData(String responseData) { this.responseData = responseData; }
    }
}
