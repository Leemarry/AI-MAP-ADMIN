package org.example.inerceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.utils.LogUtils;
import org.example.vo.UserContext;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

public class InnerRequestInterceptor implements HandlerInterceptor {

    private static final List<String> whiteList = Arrays.asList(
            "/sso/auth/login",
            "/sso/auth/verify",
            "/sso/auth/verifyTicket",
            "/sso/auth/getTicket",
            "/sso/auth/register",
            "/doc.html",
            "/swagger-ui",
            "/swagger-resources",
            "/v3/api-docs",
            "/webjars",
            "/favicon.ico"
    );

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 1. 获取当前路径
        String requestUri = request.getRequestURI();

        // 2. ✅ 白名单直接放行
        if (isWhiteList(requestUri)) {
            LogUtils.info(InnerRequestInterceptor.class, "白名单请求：{}");
            return true;
        }

        // 3. 网关/内部服务校验
        boolean isGateway = "gateway".equals(request.getHeader("X-Internal-Request"));
        boolean isInnerService = "true".equals(request.getHeader("X-Internal-Service"));

        if (!isGateway && !isInnerService) {
            response.setContentType("application/json;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"非法请求\",\"success\":false}");
            return false;
        }

        // 4. 网关请求：解析用户ID（防null报错）
        if (isGateway) {
            String userIdStr = request.getHeader("X-User-Id");
            String username = request.getHeader("X-Username");

            if (userIdStr == null || userIdStr.isEmpty()) {
                response.setContentType("application/json;charset=utf-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\",\"success\":false}");
                return false;
            }

            UserContext.set(Long.valueOf(userIdStr), username);
        }

        return true;
    }

    // ✅【关键】这里补上了 isWhiteList 方法
    private boolean isWhiteList(String path) {
        return whiteList.stream().anyMatch(whitePath -> path.startsWith(whitePath));
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        UserContext.clear();
    }
}