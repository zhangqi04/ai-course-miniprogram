package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 来源渠道配置表 source_channel
 */
@Data
@TableName("source_channel")
public class SourceChannel {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 渠道名称（如 B站） */
    private String name;

    /** 渠道编码（如 bilibili），唯一 */
    private String code;

    /** 渠道说明 */
    private String description;

    /** 排序权重 */
    private Integer sortOrder;

    /** 1:启用 0:停用 */
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
