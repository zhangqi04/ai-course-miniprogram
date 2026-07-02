package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 试听记录响应 DTO
 * 对齐前端"我的试听记录"展示需求（如后续开放该页面）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrialRecordResponse {

    private Long id;

    /** 试听课程 ID */
    private Long lessonId;

    /** 课程标题（JOIN 带出） */
    private String lessonTitle;

    /** 课程封面（JOIN 带出） */
    private String lessonCoverImage;

    /** 课程总时长（秒） */
    private Integer lessonDuration;

    /** 课程类型 video/external */
    private String lessonType;

    /**
     * 当前状态：reserve / watching / completed
     */
    private String action;

    /** 累计观看时长（秒） */
    private Integer watchDuration;

    /** 观看进度百分比（0-100） */
    private Integer watchPercentage;

    /** 是否完整观看 */
    private Boolean isCompleted;

    /** 最近一次观看时间 */
    private LocalDateTime lastWatchAt;

    /** 记录创建时间（即首次预约/观看时间） */
    private LocalDateTime createdAt;
}
