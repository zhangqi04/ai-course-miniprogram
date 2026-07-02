package com.aicourse.service;

import com.aicourse.dto.request.ActionRequest;

/**
 * 用户行为埋点服务接口
 */
public interface ActionService {

    /**
     * 记录用户行为
     * 对应接口：POST /api/actions
     *
     * @param userId  当前用户ID（未登录时为 null）
     * @param request 行为上报请求体
     * @param channel 渠道参数（来自 query param）
     */
    void record(Long userId, ActionRequest request, String channel);
}
