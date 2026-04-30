package org.example.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.common.Result;
import org.example.dto.LoginRequest;
import org.example.dto.SsoVerifyTicketRequest;
import org.example.entity.User;
import org.example.feign.FileServiceClient;
import org.example.mapper.UserMapper;
import org.example.service.AuthService;
import org.example.util.JwtUtil;
import org.example.utils.LogUtils;
import org.example.vo.LoginResponse;
import org.example.vo.SsoLoginResponse;
import org.example.vo.SsoVerifyTicketResponse;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 *
 * 功能说明：
 * - 实现用户登录、Token 校验、登出等核心认证功能
 * - 集成 Redis 实现 Token 黑名单和用户 Token 缓存
 * - 使用 MD5 加密进行密码验证
 * - 使用 JWT 生成无状态 Token
 * - 实现 SSO ticket 生成和校验功能
 *
 * 技术实现：
 * - 密码加密：Hutool 的 DigestUtil.md5Hex()
 * - Token 生成：JwtUtil 工具类
 * - 黑名单机制：Redis 存储已失效 Token
 * - 单点登录：Redis 存储当前用户有效 Token
 * - SSO ticket：UUID 生成，一次性使用，5 分钟过期
 *
 * Redis Key 设计：
 * - token_blacklist:{token} - Token 黑名单，值为 "1"
 * - user_token:{userId} - 用户当前有效 Token
 * - sso:ticket:{ticket} - SSO ticket，存储 userId 和 username
 * - sso:token:{userId} - SSO 用户 token
 * - 过期时间：7200 秒（2小时），ticket 300 秒（5分钟）
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private FileServiceClient fileServiceClient;

    /**
     * Token 黑名单 Redis Key 前缀
     */
    private static final String TOKEN_BLACKLIST_PREFIX = "token_blacklist:";

    /**
     * 用户当前有效 Token Redis Key 前缀
     */
    private static final String USER_TOKEN_PREFIX = "user_token:";

    /**
     * SSO ticket Redis Key 前缀
     */
    private static final String SSO_TICKET_PREFIX = "sso:ticket:";

    /**
     * SSO token Redis Key 前缀
     */
    private static final String SSO_TOKEN_PREFIX = "sso:token:";

    /**
     * 临时 Ticket 过期时间：30秒
     */
    private static long TEMPORARY_TICKET_EXPIRE_SECONDS;

    /**
     * 业务 Token 过期时间：2小时
     */
    private static long BUSINESS_TOKEN_EXPIRE_SECONDS;

    @Value("${sso.token.temporary-ticket-expire-seconds:30}")
    public void setTemporaryTicketExpireSeconds(long expireSeconds) {
        TEMPORARY_TICKET_EXPIRE_SECONDS = expireSeconds;
    }

    @Value("${sso.token.business-token-expire-seconds:7200}")
    public void setBusinessTokenExpireSeconds(long expireSeconds) {
        BUSINESS_TOKEN_EXPIRE_SECONDS = expireSeconds;
    }

    /**
     * 用户登录实现
     *
     * 功能说明：
     * - 根据用户名查询用户信息
     * - 验证用户账号状态
     * - MD5 加密输入密码并比对
     * - 生成 Access Token 和 Refresh Token
     * - 生成 ticket 并设置 30 秒过期
     * - 将 Token 和 ticket 存入 Redis
     *
     * 执行流程：
     * 1. 根据用户名查询用户是否存在
     * 2. 检查用户状态（status = 1 表示正常）
     * 3. 使用 Hutool 的 DigestUtil.md5Hex() 加密输入密码
     * 4. 比对数据库中的加密密码
     * 5. 使用 JwtUtil 生成 Access Token（2小时）和 Refresh Token（7天）
     * 6. 将 Access Token 存入 Redis（key: user_token:{userId}）
     * 7. 生成 ticket，存入 Redis 并设置 30 秒过期
     * 8. 返回登录响应
     *
     * @param request 登录请求（包含用户名和密码）
     * @return 登录响应（包含 Token、ticket 和用户信息）
     * @throws RuntimeException 用户不存在/账号禁用/密码错误
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        wrapper.last("LIMIT 1");
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        String inputPassword = DigestUtil.md5Hex(request.getPassword() + user.getSalt());
        if (!inputPassword.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        String businessToken = JwtUtil.generateBusinessToken(user.getId(), user.getUsername(), user.getCompanyId());
        String ssoSessionToken = JwtUtil.generateSsoSessionToken(user.getId(), user.getUsername(), user.getCompanyId());

        redisTemplate.opsForValue().set(USER_TOKEN_PREFIX + user.getId(), businessToken, BUSINESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);

        String temporaryTicket = UUID.randomUUID().toString().replace("-", "");
        String ticketInfo = user.getId() + ":" + user.getUsername() + ":" + (user.getCompanyId() != null ? user.getCompanyId() : "");
        redisTemplate.opsForValue().set(SSO_TICKET_PREFIX + temporaryTicket, ticketInfo, TEMPORARY_TICKET_EXPIRE_SECONDS, TimeUnit.SECONDS);

        String avatarUrl = getAvatarUrl(user.getAvatar());

        return LoginResponse.builder()
                .accessToken(businessToken)
                .refreshToken(ssoSessionToken)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(avatarUrl)
                .companyId(user.getCompanyId())
                .ticket(temporaryTicket)
                .build();
    }

    /**
     * Token 校验实现
     *
     * 功能说明：
     * - 检查 Token 是否在黑名单中
     * - 验证 Token 签名和格式
     * - 检查 Token 是否已过期
     * - 解析 Token 获取用户信息
     *
     * 校验顺序（性能优化）：
     * 1. 先检查 Redis 黑名单（快速失败）
     * 2. 再验证 JWT 签名和格式
     * 3. 最后检查过期时间
     *
     * 异常处理：
     * - 任何异常都返回 valid=false，不暴露具体错误信息
     * - 网关收到响应后统一返回 401
     *
     * @param token JWT Token
     * @return 校验响应（包含是否有效、用户 ID、用户名）
     */
    @Override
    public VerifyResponse verify(String token) {
        try {
            if (isTokenInBlacklist(token)) {
                return VerifyResponse.builder()
                        .valid(false)
                        .build();
            }

            if (!JwtUtil.validateToken(token)) {
                return VerifyResponse.builder()
                        .valid(false)
                        .build();
            }

            Long userId = JwtUtil.getUserId(token);
            String username = JwtUtil.getUsername(token);
            Long companyId = JwtUtil.getCompanyId(token);

            return VerifyResponse.builder()
                    .valid(true)
                    .userId(userId)
                    .username(username)
                    .companyId(companyId)
                    .build();
        } catch (Exception e) {
            return VerifyResponse.builder()
                    .valid(false)
                    .build();
        }
    }

    /**
     * 用户登出实现
     *
     * 功能说明：
     * - 从 Token 中解析用户 ID
     * - 删除 Redis 中存储的用户 Token
     * - 将当前 Token 加入黑名单
     * - 黑名单有效期与 Token 有效期一致（2小时）
     *
     * 安全特性：
     * - 登出后 Token 立即失效，无法再使用
     * - 即使 Token 未过期，加入黑名单后也会被拒绝
     * - 2小时后黑名单自动清理，释放 Redis 空间
     *
     * 异常处理：
     * - 捕获所有异常，确保登出操作不会失败
     * - 即使 Token 无效也尝试执行清理操作
     *
     * @param token JWT Token
     */
    @Override
    public void logout(String token) {
        try {
            Long userId = JwtUtil.getUserId(token);
            redisTemplate.delete(USER_TOKEN_PREFIX + userId);
            redisTemplate.delete(SSO_TOKEN_PREFIX + userId);
            redisTemplate.opsForValue().set(TOKEN_BLACKLIST_PREFIX + token, "1", BUSINESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            LogUtils.warn(AuthServiceImpl.class, "登出处理异常: " + e.getMessage());
        }
    }

    /**
     * 从 Token 中获取用户 ID 实现
     *
     * 功能说明：
     * - 调用 JwtUtil 解析 Token
     * - 提取 userId 字段
     * - 供其他微服务快速获取用户 ID
     *
     * 异常处理：
     * - 解析失败返回 null，不抛出异常
     * - 调用方需要判断返回值是否为 null
     *
     * @param token JWT Token
     * @return 用户 ID，Token 无效时返回 null
     */
    @Override
    public Long getUserIdByToken(String token) {
        try {
            return JwtUtil.getUserId(token);
        } catch (Exception e) {
            return null;
        }
    }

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
    @Override
    public SsoLoginResponse ssoLogin(LoginRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        String inputPassword = DigestUtil.md5Hex(request.getPassword() + user.getSalt());
        if (!inputPassword.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        String temporaryTicket = UUID.randomUUID().toString().replace("-", "");
        String ssoSessionToken = JwtUtil.generateSsoSessionToken(user.getId(), user.getUsername(), user.getCompanyId());

        String ticketInfo = user.getId() + ":" + user.getUsername() + ":" + (user.getCompanyId() != null ? user.getCompanyId() : "");
        redisTemplate.opsForValue().set(SSO_TICKET_PREFIX + temporaryTicket, ticketInfo, TEMPORARY_TICKET_EXPIRE_SECONDS, TimeUnit.SECONDS);

        return SsoLoginResponse.builder()
                .ticket(temporaryTicket)
                .ssoSessionToken(ssoSessionToken)
                .build();
    }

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
    @Override
    public SsoVerifyTicketResponse ssoVerifyTicket(SsoVerifyTicketRequest request) {
        String ticket = request.getTicket();
        String ticketKey = SSO_TICKET_PREFIX + ticket;

        Object ticketInfoObj = redisTemplate.opsForValue().get(ticketKey);
        if (ticketInfoObj == null) {
            throw new RuntimeException("ticket 无效或已过期");
        }

        String ticketInfo = ticketInfoObj.toString();
        String[] parts = ticketInfo.split(":");
        if (parts.length < 2) {
            throw new RuntimeException("ticket 格式错误");
        }

        Long userId = Long.parseLong(parts[0]);
        String username = parts[1];
        Long companyId = parts.length > 2 && !parts[2].isEmpty() ? Long.parseLong(parts[2]) : null;

        redisTemplate.delete(ticketKey);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        String businessToken = JwtUtil.generateBusinessToken(userId, username, companyId);
        redisTemplate.opsForValue().set(SSO_TOKEN_PREFIX + userId, businessToken, BUSINESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);

        String avatarUrl = getAvatarUrl(user.getAvatar());

        return SsoVerifyTicketResponse.builder()
                .token(businessToken)
                .userId(userId)
                .username(username)
                .nickname(user.getNickname())
                .avatarUrl(avatarUrl)
                .companyId(user.getCompanyId())
                .build();
    }

    /**
     * SSO 统一登出
     *
     * 功能说明：
     * - 清除 Redis 中存储的用户 token
     * - 将当前 token 加入黑名单
     *
     * @param token JWT Token
     */
    @Override
    public void ssoLogout(String token) {
        try {
            Long userId = JwtUtil.getUserId(token);
            redisTemplate.delete(SSO_TOKEN_PREFIX + userId);
            redisTemplate.delete(USER_TOKEN_PREFIX + userId);
            redisTemplate.opsForValue().set(TOKEN_BLACKLIST_PREFIX + token, "1", BUSINESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            LogUtils.warn(AuthServiceImpl.class, "SSO登出处理异常: " + e.getMessage());
        }
    }

    /**
     * 检查 Token 是否在黑名单中
     *
     * 功能说明：
     * - 查询 Redis 中是否存在该 Token 的黑名单记录
     * - 使用 hasKey() 方法检查 Key 是否存在
     *
     * Redis Key 格式：token_blacklist:{token}
     *
     * @param token JWT Token
     * @return true=在黑名单中，false=不在黑名单中
     */
    private boolean isTokenInBlacklist(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(TOKEN_BLACKLIST_PREFIX + token));
    }

    /**
     * 获取头像 URL
     *
     * 功能说明：
     * - 如果用户没有设置头像，返回 null
     * - 调用 file-service 获取头像预览 URL
     * - 失败时返回 null，不影响登录流程
     *
     * @param avatarId 头像文件 ID
     * @return 头像预览 URL，获取失败时返回 null
     */
    private String getAvatarUrl(Long avatarId) {
        if (avatarId == null) {
            return null;
        }
        try {
            Result<String> previewResult = fileServiceClient.getPreviewUrl(avatarId);
            if (previewResult != null && previewResult.isSuccess()) {
                return previewResult.getData();
            }
        } catch (Exception e) {
            LogUtils.warn(AuthServiceImpl.class, "获取头像URL失败: " + e.getMessage());
        }
        return null;
    }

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
    @Override
    public SsoVerifyTicketResponse getMe(String token) {
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            throw new RuntimeException("Token 无效");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        String avatarUrl = getAvatarUrl(user.getAvatar());

        return SsoVerifyTicketResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatarUrl(avatarUrl)
                .companyId(user.getCompanyId())
                .build();
    }

    /**
     * 根据 accessToken 获取新的 ticket 实现
     *
     * 功能说明：
     * - 验证 accessToken 是否有效
     * - 如果有效，生成新的 15 秒 ticket
     * - 返回 ticket
     *
     * @return 新的 ticket
     * @throws RuntimeException token 无效或已过期
     */
    @Override
    public String getTicket(String ssoSessionToken) {
        try {
            if (isTokenInBlacklist(ssoSessionToken)) {
                throw new RuntimeException("SSO 会话已失效");
            }

            if (!JwtUtil.validateToken(ssoSessionToken)) {
                throw new RuntimeException("SSO 会话无效或已过期");
            }

            Long userId = JwtUtil.getUserId(ssoSessionToken);
            String username = JwtUtil.getUsername(ssoSessionToken);

            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }

            if (user.getStatus() != 1) {
                throw new RuntimeException("账号已被禁用");
            }

            String temporaryTicket = UUID.randomUUID().toString().replace("-", "");
            String ticketInfo = user.getId() + ":" + user.getUsername() + ":" + (user.getCompanyId() != null ? user.getCompanyId() : "");
            redisTemplate.opsForValue().set(SSO_TICKET_PREFIX + temporaryTicket, ticketInfo, TEMPORARY_TICKET_EXPIRE_SECONDS, TimeUnit.SECONDS);

            return temporaryTicket;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
