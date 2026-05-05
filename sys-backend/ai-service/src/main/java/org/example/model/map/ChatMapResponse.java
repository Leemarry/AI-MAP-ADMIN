package org.example.model.map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;


/**
 * 地图对话核心响应
 * AI 大模型返回的标准格式，供前端统一解析和执行地图操作
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class ChatMapResponse {

    /**
     * 左侧聊天回复文本
     * AI 对用户查询的自然语言回复
     */
    @Schema(description = "AI 左侧聊天回复文本，大模型返回的自然语言回答内容")
    private String reply;

    /**
     * 请求ID（可选）
     * 用于追踪和调试请求
     */
    private String requestId;

    /**
     * 地图动作列表
     * 包含0个或多个地图操作指令，前端按顺序执行
     */
    private List<MapAction> actions;
}
