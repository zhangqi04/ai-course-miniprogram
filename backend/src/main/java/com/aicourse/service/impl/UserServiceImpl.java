package com.aicourse.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aicourse.common.constant.UserContext;
import com.aicourse.common.exception.BusinessException;
import com.aicourse.common.util.JwtUtil;
import com.aicourse.dto.request.LoginRequest;
import com.aicourse.dto.request.UpdateUserRequest;
import com.aicourse.dto.response.LoginResponse;
import com.aicourse.dto.response.UserInfoResponse;
import com.aicourse.entity.User;
import com.aicourse.mapper.UserMapper;
import com.aicourse.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Value("${wx.miniapp.appid:}")
    private String wxAppid;

    @Value("${wx.miniapp.secret:}")
    private String wxSecret;

    @Value("${wx.miniapp.code2session-url:https://api.weixin.qq.com/sns/jscode2session}")
    private String code2sessionUrl;

    /** 开发模式开关：为 true 时跳过微信 code2session 验证，直接用 code 模拟 openid */
    @Value("${wx.miniapp.mock-login:false}")
    private boolean mockLogin;

    // ----------------------------------------------------------------
    // 微信登录
    // ----------------------------------------------------------------

    @Override
    public LoginResponse login(LoginRequest request, String channel) {
        // 1. 用微信 code 换取 openid
        String openid = mockLogin
                ? getMockOpenid(request.getCode())
                : getOpenidFromWx(request.getCode());

        // 2. 查询用户是否已存在
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );

        // 3. 首次登录 -> 自动注册
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("微信用户");
            user.setAvatarUrl("");
            user.setChannel(StringUtils.hasText(channel) ? channel : "");
            user.setStatus(1);
            userMapper.insert(user);
            log.info("[用户注册] openid={}, channel={}", openid, channel);
        }

        // 4. 检查账号状态
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系客服");
        }

        // 5. 生成 JWT
        String token = jwtUtil.generateToken(user.getId());

        // 6. 组装返回值
        return LoginResponse.builder()
                .token(token)
                .userInfo(toUserInfoResponse(user))
                .build();
    }

    // ----------------------------------------------------------------
    // 获取用户信息
    // ----------------------------------------------------------------

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        User user = getAndCheckUser(userId);
        return toUserInfoResponse(user);
    }

    // ----------------------------------------------------------------
    // 更新用户信息
    // ----------------------------------------------------------------

    @Override
    public UserInfoResponse updateUserInfo(Long userId, UpdateUserRequest request) {
        User user = getAndCheckUser(userId);

        // 仅更新非空字段
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getAvatarUrl())) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getWechatId())) {
            user.setWechatId(request.getWechatId());
        }
        if (StringUtils.hasText(request.getChannel())) {
            user.setChannel(request.getChannel());
        }

        userMapper.updateById(user);
        log.info("[用户更新] userId={}", userId);
        return toUserInfoResponse(user);
    }

    // ----------------------------------------------------------------
    // 私有方法
    // ----------------------------------------------------------------

    /**
     * 开发模式：直接根据 code 生成一个固定前缀的模拟 openid，不调微信接口
     */
    private String getMockOpenid(String code) {
        if (!StringUtils.hasText(code)) {
            // code 为空时仍用随机值，保证每次能生成不同的用户
            return "mock_openid_dev_" + System.currentTimeMillis();
        }
        log.info("[Mock登录] 使用模拟 openid，code={}", code);
        return "mock_openid_" + code;
    }

    /**
     * 调用微信 code2session 接口获取 openid
     */
    private String getOpenidFromWx(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BusinessException(400, "code 不能为空");
        }

        if (mockLogin) {
            return getMockOpenid(code);
        }

        if (!StringUtils.hasText(wxAppid) || !StringUtils.hasText(wxSecret)) {
            throw new BusinessException(500, "微信小程序配置未启用，请在 application-dev.yml 中取消 wx.miniapp 注释并填入 AppID/Secret");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("appid", wxAppid);
        params.put("secret", wxSecret);
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");

        String responseStr;
        try {
            responseStr = HttpUtil.get(code2sessionUrl, params, 5000);
        } catch (Exception e) {
            log.error("[微信登录] 调用 code2session 接口异常", e);
            throw new BusinessException(500, "微信服务暂时不可用，请稍后重试");
        }

        JSONObject json = JSONUtil.parseObj(responseStr);

        // 微信接口报错（errcode 非 0 且存在时）
        if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
            int errcode = json.getInt("errcode");
            String errmsg = json.getStr("errmsg", "unknown");
            log.error("[微信登录] code2session 返回错误 errcode={}, errmsg={}", errcode, errmsg);
            if (errcode == 40029) {
                throw new BusinessException(400, "微信 code 无效或已过期");
            }
            if (errcode == 45011) {
                throw new BusinessException(429, "登录频率过高，请稍后重试");
            }
            throw new BusinessException(400, "微信登录失败：" + errmsg);
        }

        String openid = json.getStr("openid");
        if (!StringUtils.hasText(openid)) {
            log.error("[微信登录] openid 为空，响应={}", responseStr);
            throw new BusinessException(500, "获取微信用户信息失败");
        }

        return openid;
    }

    /**
     * 根据 userId 查询用户，不存在则抛出 401
     */
    private User getAndCheckUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(401, "用户不存在或已禁用");
        }
        return user;
    }

    /**
     * User 实体 -> UserInfoResponse DTO
     */
    private UserInfoResponse toUserInfoResponse(User user) {
        return UserInfoResponse.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .phone(user.getPhone())
                .wechatId(user.getWechatId())
                .channel(user.getChannel())
                .build();
    }
}
