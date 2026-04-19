package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天会话实体类
 * 对应数据库表 chat_session
 */
@Data
@TableName("chat_session")
public class ChatSession {

    /**
     * 会话ID，主键，雪花ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID，标识会话所属的用户
     */
    private Long userId;

    /**
     * 会话名称，用户可自定义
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
     * 会话类型，参考 ChatSessionTypeEnum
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

    /**
     * 删除时间（软删除，NULL表示未删除）
     */
    @TableLogic
    private LocalDateTime deletedAt;
}
