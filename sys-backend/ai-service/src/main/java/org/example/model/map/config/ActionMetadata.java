package org.example.model.map.config;

import lombok.Data;

import java.util.Map;

/**
 * 动作元数据
 * 控制动画、视野适配等通用配置
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class ActionMetadata {

    /**
     * 是否开启动画
     * 启用后地图操作会有平滑过渡动画
     */
    private Boolean animate;

    /**
     * 是否自动缩放视野
     * 启用后会自动调整地图视野以适配元素边界
     */
    private Boolean fitBounds;

    /**
     * 扩展字段
     * 用于兼容前端 [key: string]: any 的扩展配置
     */
    private Map<String, Object> extra;
}
