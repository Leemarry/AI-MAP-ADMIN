package org.example.model.map;

import lombok.Data;

/**
 * 地图对话请求
 * 前端发送给后端的请求格式
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class ChatMapRequest {

    /**
     * 用户输入的查询文本
     * 如："黄鹤楼在哪里"、"显示北京面积"
     */
    private String query;

    /**
     * 会话ID（可选）
     * 用于保持多轮对话上下文
     */
    private String sessionId;

    /**
     * 用户ID（可选）
     * 用于用户身份识别和个性化
     */
    private String userId;
}
