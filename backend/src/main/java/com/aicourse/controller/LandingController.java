package com.aicourse.controller;

import com.aicourse.dto.response.LandingResponse;
import com.aicourse.dto.response.Result;
import com.aicourse.service.LandingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 落地页配置接口
 * <p>
 * 对齐前端 api/landing.js：
 *   GET /api/landing  - 获取落地页动态配置（免鉴权）
 * <p>
 * 消费方：pages/index/index.vue loadData()
 * 消费字段：title / subtitle / sellPoints / targetAudience
 *           learningOutcomes / trialReminderText / teacherName 等
 */
@RestController
@RequiredArgsConstructor
public class LandingController {

    private final LandingService landingService;

    /**
     * 获取落地页配置
     * 返回：{ "code": 200, "data": { title, subtitle, sellPoints, ... } }
     */
    @GetMapping("/api/landing")
    public Result<LandingResponse> getLanding() {
        return Result.ok(landingService.getLanding());
    }
}
