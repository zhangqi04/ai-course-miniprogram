package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 落地页配置响应 DTO
 * <p>
 * 对齐前端 pages/index/index.vue 消费字段：
 *   landing.title / landing.subtitle / landing.sellPoints
 *   landing.targetAudience / landing.learningOutcomes / landing.trialReminderText
 *   landing.teacherName / landing.teacherAvatar / landing.teacherTitle / landing.teacherDesc
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandingResponse {

    private Long id;

    /** 主标题 */
    private String title;

    /** 副标题 */
    private String subtitle;

    /**
     * 课程亮点列表
     * 数据库存 JSON 字符串，此处反序列化为 List 返回
     * 前端：v-for="(point, idx) in sellPoints"
     */
    private List<String> sellPoints;

    /**
     * 适合人群（换行分隔的多条文本）
     * 前端：text.split('\n').filter(...)
     */
    private String targetAudience;

    /**
     * 学习成果列表
     * 数据库存 JSON 字符串，此处反序列化为 List 返回
     */
    private List<String> learningOutcomes;

    /** 主讲老师姓名 */
    private String teacherName;

    /** 老师头像 URL */
    private String teacherAvatar;

    /** 老师职称/头衔 */
    private String teacherTitle;

    /** 老师简介 */
    private String teacherDesc;

    /** 试听入口文案，默认"免费试听" */
    private String trialReminderText;
}
