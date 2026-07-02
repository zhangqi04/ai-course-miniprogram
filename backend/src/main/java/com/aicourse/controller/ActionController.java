package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.ActionRequest;
import com.aicourse.dto.response.Result;
import com.aicourse.service.ActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户行为埋点接口
 * <p>
 * 对齐前端 api/action.js：
 *   POST /api/actions  - 上报用户行为（需要 Bearer Token，未登录用户会 401 静默失败）
 * <p>
 * 埋点类型（actionType）：
 *   view_home / click_signup / click_trial / click_buy
 *   claim_coupon / submit_contact / click_wechat / click_group / claim_material
 */
@RestController
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    /**
     * 上报用户行为
     * <p>
     * 说明：
     * - 此接口设计上允许未登录用户调用，userId 取 UserContext（可能为 null）
     * - 埋点失败不应影响主流程，服务层内部已做容错处理
     * - 返回空 data 对象，前端一般不消费响应体
     */
    @PostMapping("/api/actions")
    public Result<Void> recordAction(
            @RequestBody ActionRequest request,
            @RequestParam(value = "channel", defaultValue = "") String channel) {
        // 从 ThreadLocal 获取 userId（鉴权拦截器已设置，若未登录此接口会被拦截返回 401）
        Long userId = UserContext.getUserId();
        actionService.record(userId, request, channel);
        return Result.ok(null);
    }
}
