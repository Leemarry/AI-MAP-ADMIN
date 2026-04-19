package org.example.controller;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.example.common.Result;
import org.example.dto.ChatSessionCreateRequest;
import org.example.dto.ChatSessionUpdateNameRequest;
import org.example.entity.ChatSession;
import org.example.service.ChatSessionService;
import org.example.utils.LogUtils;
import org.example.vo.ChatSessionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 聊天会话控制器
 * 提供会话的增删改查、顶置、举报等功能
 */
@RestController
@RequestMapping("/chat-session")
public class ChatSessionController {

    @Autowired
    private ChatSessionService chatSessionService;

    /**
     * 获取用户的会话列表
     * 支持按会话类型过滤，顶置的会话排在前面
     * 
     * @param userId 用户ID，必填
     * @param sessionType 会话类型，可选（DAILY_CHAT、PROFESSIONAL_CHAT、CREATIVE_WRITING、CODE_ASSISTANT）
     * @return 会话列表，包含会话ID、名称、是否顶置等信息
     */
    @GetMapping("/list")
    public Result<List<ChatSessionVO>> getSessionsByUserId(@RequestParam Long userId,
                                                            @RequestParam(required = false) String sessionType) {
        try {
            List<ChatSessionVO> sessions = chatSessionService.getSessionsByUserId(userId, sessionType);
            return Result.success(sessions);
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "获取会话列表失败: " + e.getMessage());
            return Result.error("获取会话列表失败");
        }
    }

    /**
     * 创建新会话
     * 
     * @param request 创建请求，包含用户ID、会话名称、会话类型
     * @return 新建会话的ID和名称
     */
    @PostMapping
    public Result<Map<String, Object>> createSession(@RequestBody ChatSessionCreateRequest request) {
        try {
            ChatSession session = chatSessionService.createSession(request);
            Map<String, Object> data = new HashMap<>();
            data.put("id", session.getId());
            data.put("sessionName", session.getSessionName());
            return Result.success(data);
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "创建会话失败: " + e.getMessage());
            return Result.error("创建会话失败");
        }
    }

    /**
     * 更新会话名称
     * 
     * @param request 更新请求，包含会话ID和新名称
     * @return 更新后的会话信息
     */
    @PutMapping("/name")
    public Result<ChatSessionVO> updateSessionName(@RequestBody ChatSessionUpdateNameRequest request) {
        try {
            ChatSession session = chatSessionService.updateSessionName(request);
            ChatSessionVO vo = new ChatSessionVO();
            BeanUtils.copyProperties(session, vo);
            return Result.success(vo);
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "更新会话名称失败: " + e.getMessage());
            return Result.error("更新会话名称失败");
        }
    }

    /**
     * 删除会话
     * 
     * @param id 会话ID
     * @return 成功返回空结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        try {
            chatSessionService.deleteSession(id);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "删除会话失败: " + e.getMessage());
            return Result.error("删除会话失败");
        }
    }

    /**
     * 切换会话顶置状态
     * 如果已顶置则取消顶置，否则设置顶置
     * 
     * @param id 会话ID
     * @return 更新后的会话信息
     */
    @PutMapping("/{id}/toggle-pin")
    public Result<ChatSessionVO> togglePin(@PathVariable Long id) {
        try {
            ChatSession session = chatSessionService.togglePin(id);
            ChatSessionVO vo = new ChatSessionVO();
            BeanUtils.copyProperties(session, vo);
            return Result.success(vo);
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "切换顶置失败: " + e.getMessage());
            return Result.error("切换顶置失败");
        }
    }

    /**
     * 举报会话
     * 举报次数加1
     * 
     * @param id 会话ID
     * @return 成功返回空结果
     */
    @PutMapping("/{id}/report")
    public Result<Void> reportSession(@PathVariable Long id) {
        try {
            chatSessionService.reportSession(id);
            return Result.success();
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "举报会话失败: " + e.getMessage());
            return Result.error("举报失败");
        }
    }

    /**
     * 获取新的会话ID（雪花ID）
     * 
     * @return 雪花ID
     */
    @GetMapping("/chat/session/new-thread-id")
    public Result<Long> getNewThreadId() {
        try {
//            Snowflake snowflake = IdUtil.getSnowflake(1, 1);
//            Long threadId = snowflake.nextId();
            // 生成雪花ID
            long threadId = IdWorker.getId();
            return Result.success(threadId);
        } catch (Exception e) {
            LogUtils.error(ChatSessionController.class, "获取新会话ID失败: " + e.getMessage());
            return Result.error("获取新会话ID失败");
        }
    }
}
