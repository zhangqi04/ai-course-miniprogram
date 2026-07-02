package com.aicourse.service;

import com.aicourse.dto.request.admin.AdminLoginRequest;
import com.aicourse.dto.response.admin.AdminLoginResponse;

/**
 * 管理员认证服务
 */
public interface AdminAuthService {

    /**
     * 管理员登录：校验用户名/密码，返回 JWT Token
     */
    AdminLoginResponse login(AdminLoginRequest request);
}
