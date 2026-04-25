package org.example.model.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * 用户输入消息
     */
    private String message;

    /**
     * 会话 ID
     */
    private String threadId;

    /**
     * 元信息，包含深度思考、工具开关等
     */
    private ChatMetadata metadata;
}
