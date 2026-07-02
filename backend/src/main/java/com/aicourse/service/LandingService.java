package com.aicourse.service;

import com.aicourse.dto.response.LandingResponse;

/**
 * 落地页配置服务接口
 */
public interface LandingService {

    /**
     * 获取当前启用的落地页配置
     * 对应接口：GET /api/landing
     */
    LandingResponse getLanding();
}
