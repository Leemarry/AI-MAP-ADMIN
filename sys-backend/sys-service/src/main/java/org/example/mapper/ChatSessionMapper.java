package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.ChatSession;

/**
 * 聊天会话数据访问层
 * 继承MyBatis Plus的BaseMapper，提供基础CRUD功能
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {
}
