package org.example.vo;

/**
 * 用户上下文工具
 * 作用：整个请求生命周期内，任何地方都能获取当前登录用户
 * 基于 ThreadLocal：每个线程独立，互不干扰（多用户不串号）
 */
public class UserContext {
    private static final ThreadLocal<VerifyResponse> USER = new ThreadLocal<>();

    public static void set(Long userId, String username) {
        VerifyResponse user = new VerifyResponse();
        user.setUserId(userId);
        user.setUsername(username);
        USER.set(user);
    }

    /**
     * 获取当前登录用户（业务代码随处调用）
     */
    public static VerifyResponse get() {
        return USER.get();
    }
    /**
     * 清除当前线程用户信息
     * 重点：Tomcat线程会复用，不清空会串用户、内存泄漏
     */
    public static void clear() {
        USER.remove();
    }
}
