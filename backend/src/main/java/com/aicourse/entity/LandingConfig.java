package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 落地页配置实体 - 对应 landing_config 表
 */
@Data
@TableName("landing_config")
public class LandingConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 主标题 */
    private String title;

    /** 副标题 */
    private String subtitle;

    /**
     * 课程亮点列表（JSON 数组字符串，如 ["名师直播授课","项目实战训练"]）
     * 前端消费：landing.sellPoints
     */
    private String sellPoints;

    /**
     * 适合人群（换行符分隔多条，前端 split('\n') 处理）
     * 前端消费：landing.targetAudience
     */
    private String targetAudience;

    /**
     * 学习成果列表（JSON 数组字符串）
     * 前端消费：landing.learningOutcomes
     */
    private String learningOutcomes;

    /** 主讲老师姓名 */
    private String teacherName;

    /** 老师头像 URL */
    private String teacherAvatar;

    /** 老师职称/头衔 */
    private String teacherTitle;

    /** 老师简介 */
    private String teacherDesc;

    /** 试听入口文案（默认"免费试听"） */
    private String trialReminderText;

    /** 是否启用：1=启用，0=停用 */
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
