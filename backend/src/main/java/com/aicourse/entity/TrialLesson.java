package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 试听课程实体 - 对应 trial_lesson 表
 */
@Data
@TableName("trial_lesson")
public class TrialLesson {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程标题 */
    private String title;

    /** 课程简介 */
    private String summary;

    /** 封面图 URL */
    private String coverImage;

    /** 视频播放 URL（lessonType=video 时有效） */
    private String videoUrl;

    /** 视频时长（秒） */
    private Integer duration;

    /** 排序权重（升序） */
    private Integer sortOrder;

    /** 课程类型：video / external */
    private String lessonType;

    /** 外链地址（lessonType=external 时有效，如小鹅通） */
    private String externalLink;

    /** 状态：1=上架，0=下架 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
