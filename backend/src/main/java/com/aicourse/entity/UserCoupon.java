package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户优惠券领取记录实体 - 对应 user_coupon 表
 * 唯一约束：(user_id, coupon_id)，同一券每人只能领一张
 */
@Data
@TableName("user_coupon")
public class UserCoupon {

    /** claimId：前端 coupon.claimId 对应此字段 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户 ID */
    private Long userId;

    /** 优惠券模板 ID，对应 coupon.id（前端 createOrder 传入的 couponId） */
    private Long couponId;

    /**
     * 使用状态 - 严格对齐前端 getCouponStatusClass / getCouponStatusText：
     *   0 → unused  未使用
     *   1 → used    已使用
     *   2 → expired 已过期（后台标记，或 endTime 过了前端也展示为 expired）
     */
    private Integer useStatus;

    /** 领取时间 */
    private LocalDateTime claimTime;

    /** 核销时间（useStatus=1 时记录） */
    private LocalDateTime useTime;

    /** 核销订单 ID */
    private Long orderId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
