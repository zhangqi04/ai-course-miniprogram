package com.aicourse.common.constant;

/**
 * 用户上下文 - 基于 ThreadLocal 在拦截器与业务层之间传递 userId
 * AuthInterceptor 写入，Controller 层读取，请求结束后清理
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}
