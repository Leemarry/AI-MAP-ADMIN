package org.example.feign;

import org.example.common.Result;
import org.example.dto.ChatSessionCreateRequest;
import org.example.dto.ChatSessionUpdateNameRequest;
import org.example.vo.ChatSessionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * sys-service Feign客户端
 * 用于ai-service远程调用sys-service的会话管理接口
 */
@FeignClient(name = "sys-service", path = "/sys/chat-session")
public interface SysServiceClient {

    /**
     * 获取用户的会话列表
     * 
     * @param userId 用户ID
     * @param sessionType 会话类型（可选）
     * @return 会话列表
     */
    @GetMapping("/list")
    Result<List<ChatSessionVO>> getSessionsByUserId(@RequestParam("userId") Long userId,
                                                    @RequestParam(value = "sessionType", required = false) String sessionType);

    /**
     * 创建新会话
     * 
     * @param request 创建请求
     * @return 新建会话的ID和名称
     */
    @PostMapping
    Result<Map<String, Object>> createSession(@RequestBody ChatSessionCreateRequest request);

    /**
     * 更新会话名称
     * 
     * @param request 更新请求
     * @return 更新后的会话信息
     */
    @PutMapping("/name")
    Result<ChatSessionVO> updateSessionName(@RequestBody ChatSessionUpdateNameRequest request);

    /**
     * 删除会话
     * 
     * @param id 会话ID
     * @return 成功返回空结果
     */
    @DeleteMapping("/{id}")
    Result<Void> deleteSession(@PathVariable("id") Long id);

    /**
     * 切换会话顶置状态
     * 
     * @param id 会话ID
     * @return 更新后的会话信息
     */
    @PutMapping("/{id}/toggle-pin")
    Result<ChatSessionVO> togglePin(@PathVariable("id") Long id);

    /**
     * 举报会话
     * 
     * @param id 会话ID
     * @return 成功返回空结果
     */
    @PutMapping("/{id}/report")
    Result<Void> reportSession(@PathVariable("id") Long id);

    /**
     * 获取新的会话ID（雪花ID）
     * 
     * @return 雪花ID
     */
    @GetMapping("/chat/session/new-thread-id")
    Result<Long> getNewThreadId();
}
