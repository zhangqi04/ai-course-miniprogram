package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 试听记录实体 - 对应 trial_record 表
 * 每个用户对每门课只有一条记录，observe → watching → completed 过程中原地更新
 * <p>
 * 额外含 @TableField(exist=false) 字段，用于 TrialRecordMapper.selectMyRecordsWithLesson
 * 联表查询时接收 trial_lesson 的基础信息，避免额外建 VO 类
 */
@Data
@TableName("trial_record")
public class TrialRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 试听课程 ID */
    private Long lessonId;

    /**
     * 当前状态：
     * reserve   - 已预约（创建但未开始播放）
     * watching  - 观看中（已开始播放，未完成）
     * completed - 已完成（看完或手动标记）
     */
    private String action;

    /** 累计观看时长（秒），前端每15秒上报一次，后端取最大值 */
    private Integer watchDuration;

    /** 观看进度百分比（0-100） */
    private Integer watchPercentage;

    /** 是否完整观看：0=否，1=是 */
    private Integer isCompleted;

    /** 最近一次观看时间 */
    private LocalDateTime lastWatchAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // ---------------------------------------------------------------
    // 以下字段不对应数据库列，仅用于 JOIN 查询结果映射
    // ---------------------------------------------------------------

    /** 课程标题（来自 trial_lesson.title）*/
    @TableField(exist = false)
    private String lessonTitle;

    /** 课程封面（来自 trial_lesson.cover_image）*/
    @TableField(exist = false)
    private String lessonCoverImage;

    /** 课程总时长秒（来自 trial_lesson.duration）*/
    @TableField(exist = false)
    private Integer lessonDuration;

    /** 课程类型（来自 trial_lesson.lesson_type）*/
    @TableField(exist = false)
    private String lessonType;
}
