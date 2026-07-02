package com.aicourse.service;

import com.aicourse.dto.request.LoginRequest;
import com.aicourse.dto.request.UpdateUserRequest;
import com.aicourse.dto.response.LoginResponse;
import com.aicourse.dto.response.UserInfoResponse;

/**
 * 用户业务接口
 */
public interface UserService {

    /**
     * 微信小程序登录
     * 流程：code -> 微信 code2session -> openid -> 新增/查询 user -> 生成 JWT -> 返回
     *
     * @param request  前端传入的 { code } + channel（query param）
     * @param channel  渠道来源（request.js 自动附加在 query 上）
     * @return LoginResponse { token, userInfo }
     */
    LoginResponse login(LoginRequest request, String channel);

    /**
     * 获取当前登录用户信息
     *
     * @param userId 当前用户 ID（由 AuthInterceptor 从 JWT 解析）
     * @return UserInfoResponse
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 更新用户信息（nickname / avatarUrl / phone / wechatId）
     *
     * @param userId  当前用户 ID
     * @param request 更新字段
     * @return 更新后的 UserInfoResponse
     */
    UserInfoResponse updateUserInfo(Long userId, UpdateUserRequest request);
}
