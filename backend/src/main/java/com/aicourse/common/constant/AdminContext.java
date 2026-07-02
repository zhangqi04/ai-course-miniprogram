package com.aicourse.common.constant;

/**
 * 管理员上下文 - ThreadLocal，供 AdminAuthInterceptor 写入，Controller/Service 读取
 * 与 UserContext 平行，互不干扰
 */
public class AdminContext {

    private static final ThreadLocal<Long> ADMIN_ID_HOLDER = new ThreadLocal<>();

    public static void setAdminId(Long adminId) {
        ADMIN_ID_HOLDER.set(adminId);
    }

    public static Long getAdminId() {
        return ADMIN_ID_HOLDER.get();
    }

    public static void clear() {
        ADMIN_ID_HOLDER.remove();
    }
}
