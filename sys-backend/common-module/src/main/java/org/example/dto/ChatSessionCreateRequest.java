package org.example.dto;

import lombok.Data;

/**
 * 创建聊天会话请求对象
 * 用于接收前端传递的创建会话参数
 */
@Data
public class ChatSessionCreateRequest {

    /**
     * 会话ID，可选，不传则由系统生成雪花ID
     */
    private Long id;

    /**
     * 用户ID，必填
     */
    private Long userId;

    /**
     * 会话名称，可选，不传则使用默认名称
     */
    private String sessionName;

    /**
     * 会话类型，可选，不传则使用默认类型日常聊天
     */
    private String sessionType;
}
