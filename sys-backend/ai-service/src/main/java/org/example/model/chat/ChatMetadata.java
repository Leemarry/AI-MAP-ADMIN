package org.example.model.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
     * 扩展字段，用于后续新增元信息
     */
    // 预留：RAG 系统库查询
    // private Boolean ragQuery = false;

    /**
     * 是否有任何功能被启用
     */
    public boolean hasAnyEnabled() {
        return Boolean.TRUE.equals(thinking)
                || Boolean.TRUE.equals(baiduBaike)
                || Boolean.TRUE.equals(bingImage);
    }
}
