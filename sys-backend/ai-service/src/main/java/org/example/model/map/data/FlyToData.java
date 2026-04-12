package org.example.model.map.data;

import lombok.Data;

/**
 * 飞行定位数据
 * 用于控制地图飞行到指定位置
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class FlyToData {

    /**
     * 经纬度坐标 [经度, 纬度]
     * 示例：[114.305393, 30.593099]
     */
    private double[] center;

    /**
     * 缩放级别
     * 范围：2-18，默认12
     */
    private Integer zoom;

    /**
     * 倾斜角（3D地图）
     * 范围：0-60
     */
    private Integer pitch;

    /**
     * 旋转角
     * 范围：0-360
     */
    private Integer bearing;
}
