package com.aicourse.service.impl;

import cn.hutool.json.JSONUtil;
import com.aicourse.dto.response.LandingResponse;
import com.aicourse.entity.LandingConfig;
import com.aicourse.mapper.LandingConfigMapper;
import com.aicourse.service.LandingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * 落地页配置业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LandingServiceImpl implements LandingService {

    private final LandingConfigMapper landingConfigMapper;

    @Override
    public LandingResponse getLanding() {
        // 取 is_active=1 的最新一条配置
        LandingConfig config = landingConfigMapper.selectOne(
                new LambdaQueryWrapper<LandingConfig>()
                        .eq(LandingConfig::getIsActive, 1)
                        .orderByDesc(LandingConfig::getId)
                        .last("LIMIT 1")
        );

        // 若数据库无配置，返回空对象（前端有 fallback 静态文案）
        if (config == null) {
            log.warn("[落地页] 未找到启用的 landing_config 配置，返回空对象");
            return LandingResponse.builder().build();
        }

        return toLandingResponse(config);
    }

    // ================================================================
    // 私有转换方法
    // ================================================================

    private LandingResponse toLandingResponse(LandingConfig config) {
        return LandingResponse.builder()
                .id(config.getId())
                .title(config.getTitle())
                .subtitle(config.getSubtitle())
                .sellPoints(parseJsonArray(config.getSellPoints(), "sellPoints", config.getId()))
                .targetAudience(config.getTargetAudience())
                .learningOutcomes(parseJsonArray(config.getLearningOutcomes(), "learningOutcomes", config.getId()))
                .teacherName(config.getTeacherName())
                .teacherAvatar(config.getTeacherAvatar())
                .teacherTitle(config.getTeacherTitle())
                .teacherDesc(config.getTeacherDesc())
                .trialReminderText(
                        StringUtils.hasText(config.getTrialReminderText())
                                ? config.getTrialReminderText()
                                : "免费试听"
                )
                .build();
    }

    /**
     * 将 JSON 数组字符串解析为 List<String>，解析失败时返回空列表
     */
    private List<String> parseJsonArray(String json, String fieldName, Long configId) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.toList(json, String.class);
        } catch (Exception e) {
            log.warn("[落地页] JSON解析失败 configId={}, field={}, json={}", configId, fieldName, json);
            return Collections.emptyList();
        }
    }
}
