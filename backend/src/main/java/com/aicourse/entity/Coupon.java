package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板实体 - 对应 coupon 表
 * 这是优惠券的"模板"，用户领取后产生 UserCoupon 记录
 */
@Data
@TableName("coupon")
public class Coupon {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 优惠券名称 */
    private String name;

    /**
     * 类型：fixed=固定减元 / percent=折扣率
     * 对齐前端 coupon.type 判断：item.type === 'fixed'
     */
    private String type;

    /**
     * 面值：
     *   fixed   -> 优惠金额（元），如 200.00
     *   percent -> 折扣率，如 0.80 表示 8 折（扣除 20%）
     */
    private BigDecimal value;

    /**
     * 折扣券最高优惠上限（元），仅 type=percent 时有意义
     * 对齐前端：Math.min(discount, c.maxAmount || discount)
     */
    private BigDecimal maxAmount;

    /** 优惠说明/使用门槛 */
    private String description;

    /** 发放总量，-1=不限量 */
    private Integer totalCount;

    /** 已领取数量（每次领取后+1） */
    private Integer claimedCount;

    /**
     * 剩余数量（不限量时为 NULL）
     * 领取时通过 WHERE remain_count > 0 的原子 UPDATE 扣减，保证不超发
     */
    private Integer remainCount;

    /** 领取开始时间（NULL=即时生效） */
    private LocalDateTime startTime;

    /** 领取截止时间（NULL=永不过期） */
    private LocalDateTime endTime;

    /** 状态：1=启用，0=停用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
