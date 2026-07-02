package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程配置实体 - 对应 course_config 表
 * 系统中同一时刻只有一条 is_active=1 的配置生效
 */
@Data
@TableName("course_config")
public class CourseConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程名称 */
    private String courseName;

    /** 课程简介 */
    private String courseDesc;

    /** 现售价（元） */
    private BigDecimal price;

    /** 原价/划线价（元） */
    private BigDecimal originalPrice;

    /** 购买跳转链接（小鹅通） */
    private String targetUrl;

    /** 是否启用：1=启用，0=停用 */
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
