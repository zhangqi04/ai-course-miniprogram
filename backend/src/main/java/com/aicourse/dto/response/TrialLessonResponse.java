package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 试听课程响应 DTO
 * <p>
 * 列表和详情共用同一结构，detail 额外含 videoUrl / externalLink
 * 对齐前端 list.vue / detail.vue 访问的字段：
 *   lesson.id / lesson.title / lesson.summary / lesson.coverImage
 *   lesson.videoUrl / lesson.duration / lesson.sortOrder
 *   lesson.lessonType / lesson.externalLink
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialLessonResponse {

    private Long id;

    /** 课程标题 */
    private String title;

    /** 课程简介 */
    private String summary;

    /** 封面图 URL */
    private String coverImage;

    /**
     * 视频播放 URL（lessonType=video 时有效）
     * 列表接口不返回此字段（减少流量），详情接口返回
     */
    private String videoUrl;

    /** 视频时长（秒），前端 formatDuration() 格式化展示 */
    private Integer duration;

    /** 排序序号，前端显示 "课程 N" */
    private Integer sortOrder;

    /**
     * 课程类型：video（内嵌视频）/ external（外链，如小鹅通）
     * 前端 lessonType === 'external' 时跳转外链页
     */
    private String lessonType;

    /**
     * 外链地址（lessonType=external 时有效）
     * 列表不返回，详情返回
     */
    private String externalLink;
}
