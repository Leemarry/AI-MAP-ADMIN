package org.example.service;

import org.example.dto.ChatSessionCreateRequest;
import org.example.dto.ChatSessionUpdateNameRequest;
import org.example.entity.ChatSession;
import org.example.vo.ChatSessionVO;

import java.util.List;

/**
 * 聊天会话服务接口
 * 定义会话管理的核心业务方法
 */
public interface ChatSessionService {

    /**
     * 根据用户ID获取会话列表
     * 顶置的会话排在前面，其余按创建时间倒序
     * 
     * @param userId 用户ID
     * @param sessionType 会话类型（可选，不传则获取所有类型）
     * @return 会话VO列表
     */
    List<ChatSessionVO> getSessionsByUserId(Long userId, String sessionType);

    /**
     * 创建新会话
     * 
     * @param request 创建请求，包含用户ID、会话名称、会话类型
     * @return 创建的会话实体
     */
    ChatSession createSession(ChatSessionCreateRequest request);

    /**
     * 更新会话名称
     * 
     * @param request 更新请求，包含会话ID和新名称
     * @return 更新后的会话实体
     */
    ChatSession updateSessionName(ChatSessionUpdateNameRequest request);

    /**
     * 删除会话
     * 使用逻辑删除，标记为已删除
     * 
     * @param id 会话ID
     */
    void deleteSession(Long id);

    /**
     * 切换会话顶置状态
     * 如果已顶置则取消顶置，否则设置顶置
     * 
     * @param id 会话ID
     * @return 更新后的会话实体
     */
    ChatSession togglePin(Long id);

    /**
     * 举报会话
     * 举报次数加1
     * 
     * @param id 会话ID
     */
    void reportSession(Long id);
}
