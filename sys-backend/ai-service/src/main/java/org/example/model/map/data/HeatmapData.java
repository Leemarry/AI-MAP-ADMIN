package org.example.model.map.data;

import lombok.Data;

/**
 * 热力图数据
 * 用于展示人口/热度等分布数据
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class HeatmapData {

    /**
     * GeoJSON 格式数据
     * 标准的 FeatureCollection 格式
     */
    private Object geojson;

    /**
     * 热力点半径
     * 单位：像素，默认20
     */
    private Integer radius;

    /**
     * 强度属性名
     * 指定 features.properties 中用于计算强度的字段名
     */
    private String intensityProperty;

    /**
     * 最小强度
     * 默认0
     */
    private Double minIntensity;

    /**
     * 最大强度
     * 默认1
     */
    private Double maxIntensity;
}
