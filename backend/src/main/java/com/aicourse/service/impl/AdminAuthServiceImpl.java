package com.aicourse.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.aicourse.common.exception.BusinessException;
import com.aicourse.common.util.JwtUtil;
import com.aicourse.dto.request.admin.AdminLoginRequest;
import com.aicourse.dto.response.admin.AdminLoginResponse;
import com.aicourse.entity.AdminUser;
import com.aicourse.mapper.AdminUserMapper;
import com.aicourse.service.AdminAuthService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 管理员认证业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final JwtUtil jwtUtil;

    @Override
    public AdminLoginResponse login(AdminLoginRequest request) {
        // 1. 查询账号
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, request.getUsername())
        );
        if (admin == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 2. 校验状态
        if (admin.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系超级管理员");
        }

        // 3. 校验密码（BCrypt）
        boolean matched;
        try {
            matched = BCrypt.checkpw(request.getPassword(), admin.getPasswordHash());
        } catch (Exception e) {
            log.error("[Admin登录] BCrypt校验异常 username={}", request.getUsername(), e);
            matched = false;
        }
        if (!matched) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 4. 更新最近登录时间
        admin.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);

        // 5. 生成管理端 JWT（role=admin）
        String token = jwtUtil.generateToken(admin.getId(), "admin");

        log.info("[Admin登录] adminId={}, username={}", admin.getId(), admin.getUsername());

        return AdminLoginResponse.builder()
                .token(token)
                .adminInfo(AdminLoginResponse.AdminInfoVO.builder()
                        .id(admin.getId())
                        .username(admin.getUsername())
                        .nickname(admin.getNickname())
                        .role(admin.getRole())
                        .build())
                .build();
    }
}
