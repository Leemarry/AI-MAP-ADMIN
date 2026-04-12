package org.example.model.map.data;

import lombok.Data;

/**
 * 折线数据
 * 用于绘制路线等线性元素
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class PolylineData {

    /**
     * 路径点集合 [[经度, 纬度], ...]
     * 示例：[[116.4074, 39.9042], [114.5148, 38.0423]]
     */
    private double[][] coordinates;

    /**
     * 线条颜色
     * 十六进制格式，如：#2563eb
     */
    private String color;

    /**
     * 线条宽度
     * 单位：像素
     */
    private Integer width;

    /**
     * 透明度
     * 范围：0-1
     */
    private Double opacity;

    /**
     * 虚线样式
     * 示例：[10, 5] 表示10像素实线，5像素空白
     */
    private Integer[] dashArray;
}
