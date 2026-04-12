package org.example.model.map.config;

import lombok.Data;

/**
 * 文本标签配置
 * 用于在线/面/点上显示文字标签
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class LabelConfig {

    /**
     * 标签文本
     */
    private String text;

    /**
     * 文字颜色
     * 十六进制格式，如：#1f2937
     */
    private String color;

    /**
     * 字体大小
     * 单位：像素，默认14
     */
    private Integer fontSize;

    /**
     * 字体粗细
     * 可选值：normal / bold / lighter / bolder
     */
    private String fontWeight;

    /**
     * 背景颜色
     * 十六进制或rgba格式
     */
    private String bgColor;

    /**
     * 内边距
     * 单位：像素
     */
    private Integer padding;

    /**
     * 圆角
     * 单位：像素
     */
    private Integer borderRadius;

    /**
     * 偏移量 [x, y]
     */
    private double[] offset;
}
