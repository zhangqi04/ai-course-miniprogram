package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学员评价实体 - 对应 review 表
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学员昵称 */
    private String studentName;

    /** 头像 URL */
    private String avatar;

    /** 评分：1-5 */
    private Integer rating;

    /** 评价正文 */
    private String content;

    /**
     * 标签（JSON 数组字符串，如 ["内容丰富","讲师专业"]）
     * MybatisPlus 不自动处理 JSON 类型，Controller 层按字符串返回，
     * 前端 item.tags 已是数组（Jackson 自动反序列化）
     */
    private String tags;

    /** 项目成果图片URL列表（JSON数组） */
    private String projectImageUrls;

    /** 就业信息：公司/职位 */
    private String employmentInfo;

    /** 作品案例图片URL列表（JSON数组） */
    private String workCaseUrls;

    /** 是否展示：1=展示，0=隐藏 */
    private Integer isShow;

    /** 排序权重 */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
