package org.example.service;

import org.example.dto.LoginRequest;
import org.example.dto.SsoVerifyTicketRequest;
import org.example.vo.LoginResponse;
import org.example.vo.SsoLoginResponse;
import org.example.vo.SsoVerifyTicketResponse;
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
 * 5. SSO 登录 - 验证账号密码，生成 ticket
 * 6. SSO 校验 ticket - 校验 ticket 并返回 token
 *
 * 使用场景：
 * - 用户登录获取 Token
 * - 网关统一鉴权
 * - 用户主动退出登录
 * - 其他微服务获取用户 ID
 * - 单点登录流程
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

    /**
     * SSO 登录 - 生成 ticket
     *
     * 功能说明：
     * - 验证用户名和密码
     * - 验证成功后生成一次性 ticket
     * - 将 ticket 存入 Redis，设置 5 分钟过期时间
     * - 返回 ticket
     *
     * @param request 登录请求（包含用户名和密码）
     * @return SSO 登录响应（包含 ticket）
     * @throws RuntimeException 用户不存在/账号禁用/密码错误
     */
    SsoLoginResponse ssoLogin(LoginRequest request);

    /**
     * SSO 校验 ticket - 校验 ticket 并返回 token
     *
     * 功能说明：
     * - 从 Redis 中获取 ticket 对应的用户信息
     * - 校验通过后立即删除 ticket（一次性使用）
     * - 生成 JWT token 并返回
     *
     * @param request 校验请求（包含 ticket）
     * @return SSO 校验响应（包含 token 和用户信息）
     * @throws RuntimeException ticket 无效或已过期
     */
    SsoVerifyTicketResponse ssoVerifyTicket(SsoVerifyTicketRequest request);

    /**
     * SSO 统一登出
     *
     * 功能说明：
     * - 清除 Redis 中存储的用户 token
     * - 将当前 token 加入黑名单
     *
     * @param token JWT Token
     */
    void ssoLogout(String token);

    /**
     * 根据 accessToken 获取新的 ticket
     *
     * 功能说明：
     * - 验证 accessToken 是否有效
     * - 如果有效，生成新的 15 秒 ticket
     * - 返回 ticket
     *
     * @param accessToken JWT accessToken
     * @return 新的 ticket
     * @throws RuntimeException token 无效或已过期
     */
    String getTicket(String accessToken);

    /**
     * 根据 token 获取当前用户信息
     *
     * 功能说明：
     * - 解析 token 获取 userId
     * - 查询用户信息
     * - 获取头像 URL
     * - 返回用户基础信息
     *
     * @param token JWT Token
     * @return 用户基础信息
     * @throws RuntimeException token 无效或用户不存在
     */
    SsoVerifyTicketResponse getMe(String token);
}
