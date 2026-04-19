package org.example.enums;

import lombok.Getter;

/**
 * 聊天会话类型枚举
 * 定义系统支持的所有会话类型
 */
@Getter
public enum ChatSessionTypeEnum {
    /**
     * 日常聊天 - 普通的AI对话
     */
    DAILY_CHAT("DAILY_CHAT", "日常聊天"),
    
    /**
     * 专业咨询 - 专业领域的问题解答
     */
    PROFESSIONAL_CHAT("PROFESSIONAL_CHAT", "专业咨询"),
    
    /**
     * 创意写作 - 文学创作、文案生成
     */
    CREATIVE_WRITING("CREATIVE_WRITING", "创意写作"),
    
    /**
     * 代码助手 - 代码编写、调试、优化
     */
    CODE_ASSISTANT("CODE_ASSISTANT", "代码助手");

    /**
     * 会话类型编码，用于数据库存储
     */
    private final String code;
    
    /**
     * 会话类型描述，用于前端展示
     */
    private final String desc;

    /**
     * 构造函数
     * 
     * @param code 类型编码
     * @param desc 类型描述
     */
    ChatSessionTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
