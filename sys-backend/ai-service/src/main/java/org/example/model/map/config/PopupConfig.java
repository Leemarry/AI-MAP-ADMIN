package org.example.model.map.config;

import lombok.Data;

/**
 * 弹窗配置
 * 点击标记点等元素时显示的信息弹窗
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class PopupConfig {

    /**
     * 弹窗标题
     */
    private String title;

    /**
     * 弹窗描述
     */
    private String description;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 是否显示关闭按钮
     * 默认true
     */
    private Boolean closeButton;

    /**
     * 偏移量
     * 弹窗相对于锚点的偏移距离
     */
    private Integer offset;

    /**
     * 自定义 HTML 内容
     * 可用于自定义弹窗内的复杂内容
     */
    private String customHtml;
}
