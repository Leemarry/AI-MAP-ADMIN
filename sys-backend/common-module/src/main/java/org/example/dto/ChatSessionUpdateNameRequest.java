package org.example.dto;

import lombok.Data;

/**
 * 更新聊天会话名称请求对象
 * 用于接收前端传递的更新名称参数
 */
@Data
public class ChatSessionUpdateNameRequest {

    /**
     * 会话ID，必填
     */
    private Long id;

    /**
     * 新的会话名称，必填
     */
    private String sessionName;
}
