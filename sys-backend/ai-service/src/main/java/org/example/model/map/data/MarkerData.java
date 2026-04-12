package org.example.model.map.data;

import lombok.Data;

/**
 * 标记点数据
 * 支持三种模式：DOM自定义 / 图标 / 图片
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class MarkerData {

    /**
     * 经纬度坐标 [经度, 纬度]
     * 示例：[114.305393, 30.593099]
     */
    private double[] coordinates;

    /**
     * 标记类型
     * 可选值：dom（自定义DOM）/ icon（图标）/ image（图片）
     */
    private String markerType;

    /**
     * 颜色
     * 十六进制格式，如：#2563eb
     */
    private String color;

    /**
     * 图标名
     * 当 markerType 为 icon 时使用，如：el-icon-location
     */
    private String icon;

    /**
     * 图片地址
     * 当 markerType 为 image 时使用
     */
    private String imageUrl;

    /**
     * 大小
     * 像素值，默认32
     */
    private Integer size;

    /**
     * 偏移量 [x, y]
     * 单位：像素
     */
    private double[] offset;
}
