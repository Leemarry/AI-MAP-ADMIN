package org.example.inerceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.vo.UserContext;
import org.springframework.web.servlet.HandlerInterceptor;

public class InnerRequestInterceptor implements HandlerInterceptor {

    /**
     * 请求进入Controller之前执行
     * 作用：鉴权 + 设置用户信息
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 判断是否是网关过来的请求
        boolean isGateway = "gateway".equals(request.getHeader("X-Internal-Request"));
        // 判断是否是微服务内部调用
        boolean isInnerService = "true".equals(request.getHeader("X-Internal-Service"));

        // 不是网关、也不是内部服务 → 直接拒绝 401，并返回JSON提示
        if (!isGateway && !isInnerService) {
            response.setContentType("application/json;charset=utf-8");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            // 输出到客户端
            // ✅ 原生 JSON，不依赖任何工具包
            String json = "{"
                    + "\"code\": 401,"
                    + "\"message\": \"非法请求：禁止直接访问服务接口，请通过网关访问\","
                    + "\"success\": false"
                    + "}";

            response.getWriter().write(json);
            return false; // 不放行
        }

        // 如果是网关请求 → 从请求头取出用户信息存入上下文
        String userIdStr = request.getHeader("X-User-Id");
        String username = request.getHeader("X-Username");
        if (userIdStr != null && !userIdStr.isEmpty() && username != null && !username.isEmpty()) {
            UserContext.set(Long.valueOf(userIdStr), username);
        }
        if (isGateway) {
            if (userIdStr == null || userIdStr.isEmpty()) {
                response.setContentType("application/json;charset=utf-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\",\"success\":false}");
                return false;
            }
            UserContext.set(Long.valueOf(userIdStr), username);
        }

        return true; // 放行
    }


    /**
     * 请求完全结束后执行（视图渲染后）
     * 重点保证：
     * 1. 不管成功/失败/报错/异常/401/500 → 一定执行
     * 2. 一定清理 ThreadLocal
     * 3. 绝对不会串用户、绝对不会内存泄漏
     */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) throws Exception {
        // 这里一定会执行！！！
        UserContext.clear();
    }


}