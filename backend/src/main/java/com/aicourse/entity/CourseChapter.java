package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程大纲章节实体 - 对应 course_chapter 表
 */
@Data
@TableName("course_chapter")
public class CourseChapter {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属课程 ID */
    private Long courseId;

    /** 章节名称 */
    private String chapterName;

    /** 节数 */
    private Integer lessonCount;

    /** 时长描述（如 "2小时30分"，前端直接展示） */
    private String duration;

    /** 排序权重（升序） */
    private Integer sortOrder;

    /**
     * 章节内容列表（JSON数组，每项含 title/summary）
     * 如 [{"title":"什么是AI","summary":"了解AI基本概念"},...]
     */
    private String content;

    /** 作业安排描述，如 "实现一个线性回归模型" */
    private String homeworkDesc;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
