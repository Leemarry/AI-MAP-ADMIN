package org.example.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.dto.ChatSessionCreateRequest;
import org.example.dto.ChatSessionUpdateNameRequest;
import org.example.entity.ChatSession;
import org.example.enums.ChatSessionTypeEnum;
import org.example.mapper.ChatSessionMapper;
import org.example.service.ChatSessionService;
import org.example.utils.LogUtils;
import org.example.vo.ChatSessionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天会话服务实现类
 * 实现会话的增删改查、顶置、举报等核心业务逻辑
 */
@Service
public class ChatSessionServiceImpl implements ChatSessionService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    /**
     * 根据用户ID获取会话列表
     * 支持按会话类型过滤，顶置的会话排在前面
     * 
     * @param userId 用户ID
     * @param sessionType 会话类型（可选）
     * @return 会话VO列表
     */
    @Override
    public List<ChatSessionVO> getSessionsByUserId(Long userId, String sessionType) {
        try {
            // 构建查询条件
            LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ChatSession::getUserId, userId);
            
            // 如果指定了会话类型则添加过滤条件
            if (sessionType != null && !sessionType.isEmpty()) {
                wrapper.eq(ChatSession::getSessionType, sessionType);
            }
            
            // 排序：先按顶置状态降序，再按创建时间降序
            wrapper.orderByDesc(ChatSession::getIsPinned)
                   .orderByDesc(ChatSession::getCreatedAt);
            
            // 查询数据库
            List<ChatSession> list = chatSessionMapper.selectList(wrapper);
            
            // 转换为VO对象返回
            return list.stream()
                       .map(item -> BeanUtil.copyProperties(item, ChatSessionVO.class))
                       .collect(Collectors.toList());
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "查询用户会话列表失败: " + e.getMessage());
            throw new RuntimeException("查询会话列表失败", e);
        }
    }

    /**
     * 创建新会话
     * 设置默认值：不顶置、举报次数0、默认会话类型为日常聊天
     * 
     * @param request 创建请求
     * @return 创建的会话实体
     */
    @Override
    public ChatSession createSession(ChatSessionCreateRequest request) {
        try {
            ChatSession session = new ChatSession();
            if (request.getId() != null) {
                session.setId(request.getId());
            }
            session.setUserId(request.getUserId());
            session.setSessionName(request.getSessionName() != null ? request.getSessionName() : "新对话");
            session.setIsPinned(0);
            session.setReportCount(0);
            session.setSessionType(request.getSessionType() != null ? request.getSessionType() : ChatSessionTypeEnum.DAILY_CHAT.getCode());

            chatSessionMapper.insert(session);
            return session;
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "创建会话失败: " + e.getMessage());
            throw new RuntimeException("创建会话失败", e);
        }
    }

    /**
     * 更新会话名称
     * 
     * @param request 更新请求，包含会话ID和新名称
     * @return 更新后的会话实体
     */
    @Override
    public ChatSession updateSessionName(ChatSessionUpdateNameRequest request) {
        try {
            // 构建更新条件
            LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(ChatSession::getId, request.getId())
                   .set(ChatSession::getSessionName, request.getSessionName());
            
            // 执行更新
            chatSessionMapper.update(null, wrapper);
            
            // 返回更新后的数据
            return chatSessionMapper.selectById(request.getId());
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "更新会话名称失败: " + e.getMessage());
            throw new RuntimeException("更新会话名称失败", e);
        }
    }

    /**
     * 删除会话
     * 使用MyBatis Plus的逻辑删除，不物理删除数据
     * 
     * @param id 会话ID
     */
    @Override
    public void deleteSession(Long id) {
        try {
            chatSessionMapper.deleteById(id);
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "删除会话失败: " + e.getMessage());
            throw new RuntimeException("删除会话失败", e);
        }
    }

    /**
     * 切换会话顶置状态
     * 先查询当前状态，然后取反
     * 
     * @param id 会话ID
     * @return 更新后的会话实体
     */
    @Override
    public ChatSession togglePin(Long id) {
        try {
            // 先查询会话是否存在
            ChatSession session = chatSessionMapper.selectById(id);
            if (session == null) {
                throw new RuntimeException("会话不存在");
            }
            
            // 计算新的顶置状态：1变0，0变1
            Integer newPinned = session.getIsPinned() == 1 ? 0 : 1;
            
            // 构建更新条件
            LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(ChatSession::getId, id)
                   .set(ChatSession::getIsPinned, newPinned);
            
            // 执行更新
            chatSessionMapper.update(null, wrapper);
            
            // 返回更新后的数据
            return chatSessionMapper.selectById(id);
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "切换会话顶置失败: " + e.getMessage());
            throw new RuntimeException("切换顶置失败", e);
        }
    }

    /**
     * 举报会话
     * 举报次数加1
     * 
     * @param id 会话ID
     */
    @Override
    public void reportSession(Long id) {
        try {
            // 先查询会话是否存在
            ChatSession session = chatSessionMapper.selectById(id);
            if (session == null) {
                throw new RuntimeException("会话不存在");
            }
            
            // 构建更新条件：举报次数加1
            LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(ChatSession::getId, id)
                   .set(ChatSession::getReportCount, session.getReportCount() + 1);
            
            // 执行更新
            chatSessionMapper.update(null, wrapper);
        } catch (Exception e) {
            LogUtils.error(ChatSessionServiceImpl.class, "举报会话失败: " + e.getMessage());
            throw new RuntimeException("举报失败", e);
        }
    }
}
