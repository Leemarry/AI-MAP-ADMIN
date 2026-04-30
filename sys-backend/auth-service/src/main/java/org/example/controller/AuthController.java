package org.example.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.example.common.Result;
import org.example.dto.LoginRequest;
import org.example.dto.SsoVerifyTicketRequest;
import org.example.service.AuthService;
import org.example.utils.LogUtils;
import org.example.vo.LoginResponse;
import org.example.vo.SsoLoginResponse;
import org.example.vo.SsoVerifyTicketResponse;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/auth"})
public class AuthController {

    private static final String LOGIN_URL = "http://localhost:8025/#/login";

    @Autowired
    private AuthService authService;

    /**
     * 用户登录接口
     *
     * 功能说明：
     * - 验证用户名和密码
     * - 验证成功后生成三个 Token：
     *   1. 业务 Token（accessToken）：2小时过期，用于业务系统 API 调用
     *   2. SSO 会话 Token（refreshToken）：7天过期，用于无感刷新获取新 Ticket
     *   3. 临时 Ticket：30秒过期，用于一次性换取业务 Token
     * - 将 SSO 会话 Token 设置到 HttpOnly Cookie 中
     *
     * Cookie 设置说明：
     * - Cookie 名称：sso_session_token
     * - Cookie 内容：SSO 会话 Token（JWT 格式）
     * - HttpOnly：true（前端 JavaScript 无法读取，防 XSS）
     * - MaxAge：7天（604800秒）
     * - Path：/（全站点生效）
     *
     * @param request 登录请求（包含用户名和密码）
     * @param httpServletResponse HTTP 响应对象，用于设置 Cookie
     * @return 登录响应（包含业务 Token、SSO 会话 Token、用户信息、临时 Ticket）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request, HttpServletResponse httpServletResponse) {
        try {
            LoginResponse response = authService.login(request);
            response.setPortalUrl("http://localhost:8025/#/portal");
            Cookie sessionCookie = new Cookie("sso_session_token", response.getRefreshToken());
            sessionCookie.setHttpOnly(true);
            sessionCookie.setMaxAge(7 * 24 * 3600);
            sessionCookie.setPath("/");
            httpServletResponse.addCookie(sessionCookie);

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 业务 Token 校验接口
     *
     * 功能说明：
     * - 从 Authorization Header 中提取 Bearer Token
     * - 校验 Token 是否在黑名单中
     * - 校验 Token 签名和过期时间
     * - 解析 Token 获取用户信息
     *
     * @param authHeader Authorization Header（格式：Bearer {token}）
     * @return 校验响应（包含是否有效、用户 ID、用户名）
     */
    @PostMapping("/verify")
    public Result<VerifyResponse> verify(@RequestHeader("Authorization") String authHeader) {
        LogUtils.info(AuthController.class, "Authorization: " + authHeader);
        String token = authHeader.replace("Bearer ", "");
        VerifyResponse response = authService.verify(token);
        return Result.success(response);
    }

    /**
     * 用户登出接口
     *
     * 功能说明：
     * - 从 Authorization Header 中提取 Bearer Token
     * - 将 Token 加入黑名单
     * - 删除 Redis 中存储的用户 Token
     *
     * @param authHeader Authorization Header（格式：Bearer {token}）
     * @return 空响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return Result.success();
    }

    /**
     * 从 Token 获取用户 ID 接口
     *
     * 功能说明：
     * - 从 Authorization Header 中提取 Bearer Token
     * - 解析 Token 获取用户 ID
     *
     * @param authHeader Authorization Header（格式：Bearer {token}）
     * @return 用户 ID
     */
    @GetMapping("/user-id")
    public Result<Long> getUserId(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = authService.getUserIdByToken(token);
        if (userId == null) {
            return Result.error("Token 无效");
        }
        return Result.success(userId);
    }

    /**
     * SSO 登录接口
     *
     * 功能说明：
     * - 验证用户名和密码
     * - 验证成功后生成：
     *   1. SSO 会话 Token：7天过期，用于无感刷新获取新 Ticket
     *   2. 临时 Ticket：30秒过期，用于一次性换取业务 Token
     * - 将 SSO 会话 Token 设置到 HttpOnly Cookie 中
     *
     * Cookie 设置说明：
     * - Cookie 名称：sso_session_token
     * - Cookie 内容：SSO 会话 Token（JWT 格式）
     * - HttpOnly：true（前端 JavaScript 无法读取，防 XSS）
     * - MaxAge：7天（604800秒）
     * - Path：/（全站点生效）
     *
     * @param request 登录请求（包含用户名和密码）
     * @param httpServletResponse HTTP 响应对象，用于设置 Cookie
     * @return SSO 登录响应（包含临时 Ticket 和 SSO 会话 Token）
     */
    @PostMapping("/ssoLogin")
    public Result<SsoLoginResponse> ssoLogin(@RequestBody LoginRequest request, HttpServletResponse httpServletResponse) {
        try {
            SsoLoginResponse response = authService.ssoLogin(request);

            Cookie sessionCookie = new Cookie("sso_session_token", response.getSsoSessionToken());
            sessionCookie.setHttpOnly(true);
            sessionCookie.setMaxAge(7 * 24 * 3600);
            sessionCookie.setPath("/");
            httpServletResponse.addCookie(sessionCookie);

            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * SSO 校验 Ticket 接口
     *
     * 功能说明：
     * - 从 Redis 中验证 Ticket 是否有效
     * - 验证通过后立即删除 Ticket（一次性使用）
     * - 生成业务 Token（2小时过期）
     *
     * @param request 校验请求（包含 Ticket）
     * @return SSO 校验响应（包含业务 Token 和用户信息）
     */
    @PostMapping("/verifyTicket")
    public Result<SsoVerifyTicketResponse> ssoVerifyTicket(@RequestBody SsoVerifyTicketRequest request) {
        try {
            SsoVerifyTicketResponse response = authService.ssoVerifyTicket(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * SSO 获取新 Ticket 接口
     *
     * 功能说明：
     * - 从 Cookie 中读取 SSO 会话 Token（sso_session_token）
     * - 验证 SSO 会话 Token 是否有效（检查黑名单、验证签名、检查过期）
     * - 验证通过后生成新的临时 Ticket（30秒过期）
     *
     * 使用场景：
     * - 业务系统 Token 过期后，重定向到 SSO 登录页
     * - SSO 登录页自动调用此接口获取新 Ticket
     * - 使用新 Ticket 重定向回业务系统换取新的业务 Token
     * - 实现无感刷新，用户无需重新输入账号密码
     *getTicket
     * @param ssoSessionToken SSO 会话 Token（从 Cookie 中读取）
     * @return 新的临时 Ticket
     */
    @GetMapping("/getTicket")
    public Result<String> getTicket(@CookieValue(value = "sso_session_token", required = false) String ssoSessionToken) {
        try {
            if (ssoSessionToken == null) {
                LogUtils.warn(AuthController.class, "未找到 sso_session_token");
                return Result.error("未找到有效在线登录凭证");
            }
            String ticket = authService.getTicket(ssoSessionToken);
            return Result.success(ticket);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息接口
     *
     * 功能说明：
     * - 从 Authorization Header 中提取 Bearer Token
     * - 解析 Token 获取用户 ID
     * - 查询用户基础信息（用户名、昵称、头像）
     * - 返回用户信息用于前端展示
     *
     * @param authHeader Authorization Header（格式：Bearer {token}）
     * @return 用户信息（包含用户 ID、用户名、昵称、头像URL）
     */
    @GetMapping("/me")
    public Result<SsoVerifyTicketResponse> me(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            SsoVerifyTicketResponse response = authService.getMe(token);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
