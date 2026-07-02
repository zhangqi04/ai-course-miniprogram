package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.LoginRequest;
import com.aicourse.dto.request.UpdateUserRequest;
import com.aicourse.dto.response.LoginResponse;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.UserInfoResponse;
import com.aicourse.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户接口
 * <p>
 * 对齐前端 api/user.js：
 *   POST  /api/user/login   - 微信登录（不需要鉴权）
 *   GET   /api/user/info    - 获取用户信息（需要 JWT）
 *   PUT   /api/user/info    - 更新用户信息（需要 JWT）
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 微信小程序登录
     * <p>
     * 请求体：{ "code": "wx_code" }
     * 渠道：request.js 自动附加 ?channel=xxx（query param）
     * 返回：{ "code": 200, "message": "success", "data": { "token": "...", "userInfo": {...} } }
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            @RequestParam(value = "channel", defaultValue = "") String channel) {
        LoginResponse resp = userService.login(request, channel);
        return Result.ok(resp);
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 返回：{ "code": 200, "data": { "id": 1, "nickname": "...", "avatarUrl": "..." } }
     */
    @GetMapping("/info")
    public Result<UserInfoResponse> getUserInfo() {
        Long userId = UserContext.getUserId();
        UserInfoResponse resp = userService.getUserInfo(userId);
        return Result.ok(resp);
    }

    /**
     * 更新用户信息
     * <p>
     * 请求体：{ "nickname": "...", "avatarUrl": "..." }（字段均为可选）
     * 返回：{ "code": 200, "data": { ...更新后的用户信息 } }
     */
    @PutMapping("/info")
    public Result<UserInfoResponse> updateUserInfo(
            @RequestBody UpdateUserRequest request) {
        Long userId = UserContext.getUserId();
        UserInfoResponse resp = userService.updateUserInfo(userId, request);
        return Result.ok(resp);
    }
}
