package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 二维码实体 - 对应 qrcode 表
 */
@Data
@TableName("qrcode")
public class Qrcode {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 名称/用途描述 */
    private String name;

    /** 二维码图片 URL */
    private String imageUrl;

    /** 扫码目标链接 */
    private String targetUrl;

    /** 渠道标识 */
    private String channel;

    /** 排序权重 */
    private Integer sortOrder;

    /** 是否启用：1=启用，0=停用 */
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
