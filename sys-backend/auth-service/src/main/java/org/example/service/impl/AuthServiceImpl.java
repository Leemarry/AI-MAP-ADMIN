package org.example.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.dto.LoginRequest;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.example.service.AuthService;
import org.example.util.JwtUtil;
import org.example.vo.LoginResponse;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 * 
 * 功能说明：
 * - 实现用户登录、Token 校验、登出等核心认证功能
 * - 集成 Redis 实现 Token 黑名单和用户 Token 缓存
 * - 使用 MD5 加密进行密码验证
 * - 使用 JWT 生成无状态 Token
 * 
 * 技术实现：
 * - 密码加密：Hutool 的 DigestUtil.md5Hex()
 * - Token 生成：JwtUtil 工具类
 * - 黑名单机制：Redis 存储已失效 Token
 * - 单点登录：Redis 存储当前用户有效 Token
 * 
 * Redis Key 设计：
 * - token_blacklist:{token} - Token 黑名单，值为 "1"
 * - user_token:{userId} - 用户当前有效 Token
 * - 过期时间：7200 秒（2小时）
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Token 黑名单 Redis Key 前缀
     */
    private static final String TOKEN_BLACKLIST_PREFIX = "token_blacklist:";
    
    /**
     * 用户当前有效 Token Redis Key 前缀
     */
    private static final String USER_TOKEN_PREFIX = "user_token:";

    /**
     * 用户登录实现
     * 
     * 功能说明：
     * - 根据用户名查询用户信息
     * - 验证用户账号状态
     * - MD5 加密输入密码并比对
     * - 生成 Access Token 和 Refresh Token
     * - 将 Token 存入 Redis
     * 
     * 执行流程：
     * 1. 根据用户名查询用户是否存在
     * 2. 检查用户状态（status = 1 表示正常）
     * 3. 使用 Hutool 的 DigestUtil.md5Hex() 加密输入密码
     * 4. 比对数据库中的加密密码
     * 5. 使用 JwtUtil 生成 Access Token（2小时）和 Refresh Token（7天）
     * 6. 将 Access Token 存入 Redis（key: user_token:{userId}）
     * 7. 返回登录响应
     * 
     * @param request 登录请求（包含用户名和密码）
     * @return 登录响应（包含 Token 和用户信息）
     * @throws RuntimeException 用户不存在/账号禁用/密码错误
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        String inputPassword = DigestUtil.md5Hex(request.getPassword());
        System.out.println(inputPassword);
        if (!inputPassword.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        String accessToken = JwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = JwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        redisTemplate.opsForValue().set(USER_TOKEN_PREFIX + user.getId(), accessToken, 7200, TimeUnit.SECONDS);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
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

            return VerifyResponse.builder()
                    .valid(true)
                    .userId(userId)
                    .username(username)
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
            redisTemplate.opsForValue().set(TOKEN_BLACKLIST_PREFIX + token, "1", 7200, TimeUnit.SECONDS);
        } catch (Exception e) {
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
}
