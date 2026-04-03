package org.example.service;

import org.example.dto.LoginRequest;
import org.example.vo.LoginResponse;
import org.example.vo.VerifyResponse;

/**
 * 认证服务接口
 * 
 * 功能说明：
 * - 提供用户登录、Token 校验、登出等核心认证功能
 * - 作为认证中心，为整个微服务系统提供统一的认证能力
 * 
 * 核心功能：
 * 1. 用户登录 - 验证账号密码，颁发 JWT Token
 * 2. Token 校验 - 验证 Token 有效性（给网关用）
 * 3. 用户登出 - 将 Token 加入黑名单，立即失效
 * 4. Token 解析 - 从 Token 中提取用户 ID
 * 
 * 使用场景：
 * - 用户登录获取 Token
 * - 网关统一鉴权
 * - 用户主动退出登录
 * - 其他微服务获取用户 ID
 */
public interface AuthService {
    
    /**
     * 用户登录
     * 
     * 功能说明：
     * - 验证用户名和密码
     * - 验证成功后生成 Access Token 和 Refresh Token
     * - 将 Access Token 存入 Redis（用于单点登录控制）
     * - 返回用户基本信息和 Token
     * 
     * 验证流程：
     * 1. 根据用户名查询用户是否存在
     * 2. 检查用户账号状态（是否禁用）
     * 3. MD5 加密输入密码，与数据库比对
     * 4. 验证通过，生成 JWT Token
     * 
     * @param request 登录请求（包含用户名和密码）
     * @return 登录响应（包含 Token 和用户信息）
     * @throws RuntimeException 用户不存在/账号禁用/密码错误
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * Token 校验（核心！给网关用）
     * 
     * 功能说明：
     * - 校验 Token 是否有效
     * - 检查 Token 是否在黑名单中
     * - 检查 Token 是否已过期
     * - 检查 Token 签名是否正确
     * 
     * 校验顺序：
     * 1. 先检查是否在 Redis 黑名单
     * 2. 再检查 Token 格式和签名
     * 3. 最后检查是否过期
     * 
     * @param token JWT Token
     * @return 校验响应（包含是否有效、用户 ID、用户名）
     */
    VerifyResponse verify(String token);
    
    /**
     * 用户登出
     * 
     * 功能说明：
     * - 将当前 Token 加入 Redis 黑名单
     * - 立即失效该 Token
     * - 清理 Redis 中存储的用户 Token
     * - 黑名单有效期为 2 小时（与 Token 有效期一致）
     * 
     * 安全特性：
     * - 登出后 Token 无法再使用
     * - 支持多端登录时只登出当前端
     * 
     * @param token JWT Token
     */
    void logout(String token);
    
    /**
     * 从 Token 中获取用户 ID
     * 
     * 功能说明：
     * - 解析 JWT Token
     * - 提取 userId 字段
     * - 供其他微服务快速获取用户 ID
     * 
     * @param token JWT Token
     * @return 用户 ID，Token 无效时返回 null
     */
    Long getUserIdByToken(String token);
}
