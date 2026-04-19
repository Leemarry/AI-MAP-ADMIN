package org.example.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天会话VO对象
 * 用于返回给前端的会话数据，不包含敏感信息
 */
@Data
public class ChatSessionVO {

    /**
     * 会话ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 会话名称
     */
    private String sessionName;

    /**
     * 是否顶置，0-否，1-是
     */
    private Integer isPinned;

    /**
     * 举报次数
     */
    private Integer reportCount;

    /**
     * 会话类型
     */
    private String sessionType;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
