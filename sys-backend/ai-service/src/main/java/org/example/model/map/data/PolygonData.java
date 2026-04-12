package org.example.model.map.data;

import lombok.Data;

/**
 * 多边形数据
 * 用于绘制区域/范围等多边形元素
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class PolygonData {

    /**
     * 面坐标 [[[外圈经纬度], [内圈经纬度], ...]]
     * GeoJSON 格式的面坐标，第一维数组是多个Ring（外圈和内圈孔洞）
     * 示例：[[[115.41875, 39.442361], [116.7572, 39.442361], [116.7572, 40.006944], [115.41875, 40.006944], [115.41875, 39.442361]]]
     */
    private double[][][] coordinates;

    /**
     * 填充颜色
     * 十六进制或rgba格式，如：rgba(37, 99, 235, 0.15)
     */
    private String fillColor;

    /**
     * 填充透明度
     * 范围：0-1
     */
    private Double fillOpacity;

    /**
     * 边框颜色
     * 十六进制格式，如：#2563eb
     */
    private String strokeColor;

    /**
     * 边框宽度
     * 单位：像素
     */
    private Integer strokeWidth;

    /**
     * 边框透明度
     * 范围：0-1
     */
    private Double strokeOpacity;
}
