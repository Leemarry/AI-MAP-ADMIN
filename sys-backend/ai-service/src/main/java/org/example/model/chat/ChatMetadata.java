package org.example.model.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.enums.ExpertMode;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMetadata {

    /**
     * 是否开启深度思考模式
     */
    private Boolean thinking = false;

    /**
     * 是否启用百度百科工具
     */
    private Boolean baiduBaike = false;

    /**
     * 是否启用必应图片工具
     */
    private Boolean bingImage = false;

    /**
     * 专家模式（MAP_MASTER=地图大师, SYSTEM_ADVISOR=系统顾问），null 表示未选择
     */
    private ExpertMode expertMode;

    /**
     * 是否有任何功能被启用
     */
    public boolean hasAnyEnabled() {
        return Boolean.TRUE.equals(thinking)
                || Boolean.TRUE.equals(baiduBaike)
                || Boolean.TRUE.equals(bingImage)
                || expertMode != null;
    }
}
