package org.example.model.map;

import lombok.Data;
import org.example.model.map.config.ActionMetadata;
import org.example.model.map.config.LabelConfig;
import org.example.model.map.config.PopupConfig;
import org.example.model.map.enums.ActionTypeEnum;

/**
 * 地图动作
 * 核心结构单元，包含一个完整的地图操作指令
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class MapAction {

    /**
     * 唯一标识符
     * 建议格式：action_时间戳_随机字符串
     */
    private String id;

    /**
     * 动作类型
     * 决定 data 字段的具体数据类型
     */
    private ActionTypeEnum type;

    /**
     * 动作数据
     * 具体类型由 type 决定：
     * - FLY_TO: FlyToData
     * - MARKER: MarkerData
     * - POLYLINE: PolylineData
     * - POLYGON: PolygonData
     * - HEATMAP: HeatmapData
     * - RESET_MAP / CLEAR_LAYERS / HIDE_ALL / SHOW_ALL: ResetData
     */
    private Object data;

    /**
     * 弹窗配置（可选）
     * 用于 MARKER/POLYLINE/POLYGON 等元素点击时显示弹窗
     */
    private PopupConfig popup;

    /**
     * 标签配置（可选）
     * 用于 MARKER/POLYLINE/POLYGON 等元素上显示文字标签
     */
    private LabelConfig label;

    /**
     * 元数据
     * 包含动画、视野适配等通用配置
     */
    private ActionMetadata metadata;
}
