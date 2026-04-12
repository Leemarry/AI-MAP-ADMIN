package org.example.model.map.enums;

import lombok.Getter;

/**
 * 地图动作类型枚举
 * 对应前端 ActionType，定义所有支持的地图操作类型
 *
 * @author MPA
 * @version 1.0.0
 */
@Getter
public enum ActionTypeEnum {

    /**
     * 飞行定位 - 控制地图飞行到指定位置
     */
    FLY_TO,

    /**
     * 标记点 - 在地图上添加标记，支持 DOM/图标/图片 三种模式
     */
    MARKER,

    /**
     * 折线 - 绘制路线等线性元素
     */
    POLYLINE,

    /**
     * 多边形 - 绘制区域/范围等多边形元素
     */
    POLYGON,

    /**
     * 热力图 - 展示人口/热度等分布数据
     */
    HEATMAP,

    /**
     * 重置地图 - 将地图恢复到初始状态
     */
    RESET_MAP,

    /**
     * 清除图层 - 清除所有地图图层元素
     */
    CLEAR_LAYERS,

    /**
     * 隐藏所有 - 隐藏所有地图元素
     */
    HIDE_ALL,

    /**
     * 显示所有 - 显示所有地图元素
     */
    SHOW_ALL
}
