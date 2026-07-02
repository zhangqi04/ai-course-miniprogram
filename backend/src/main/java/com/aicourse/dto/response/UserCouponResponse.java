package com.aicourse.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户券包响应（我的优惠券）
 * 对齐前端 claim.vue myCoupons 和 buy/index.vue myCoupons 两个消费场景：
 * <pre>
 * ---- claim.vue myCoupons ----
 *   item.claimId      → user_coupon.id（v-for key）
 *   item.type         → 'fixed' | 'percent'
 *   item.value        → 面值
 *   item.name         → 券名
 *   item.useStatus    → 0:未使用 1:已使用 2:已过期（getCouponStatusClass 判断依据）
 *   item.endTime      → 截止时间
 *
 * ---- buy/index.vue myCoupons ----
 *   coupon.claimId || coupon.id  → key & selectedCouponId
 *   coupon.id                    → createOrder 时传给后端的 couponId
 *   coupon.type / coupon.value   → 前端计算折扣
 *   coupon.maxAmount             → percent 折扣上限
 *   coupon.name                  → 显示名称
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCouponResponse {

    /**
     * 领取记录 ID（claimId）
     * 前端：coupon.claimId || coupon.id 作为列表 key
     */
    private Long claimId;

    /**
     * 优惠券模板 ID
     * 前端 createOrder 传入：couponId: selectedCoupon.value?.id
     */
    private Long id;

    /** 优惠券名称 */
    private String name;

    /** 类型：fixed / percent */
    private String type;

    /**
     * 面值（fixed=金额, percent=折扣率）
     * 前端计算折扣：
     *   fixed   → discountAmount = c.value
     *   percent → discountAmount = min(price * (1 - c.value), c.maxAmount || ∞)
     */
    private BigDecimal value;

    /** 折扣上限（percent 类型专用） */
    private BigDecimal maxAmount;

    /** 使用说明 */
    private String description;

    /**
     * 使用状态 - 严格对齐前端逻辑：
     *   0 → getCouponStatusClass 返回 'unused'  → 按钮/文字：未使用
     *   1 → getCouponStatusClass 返回 'used'    → 置灰，文字：已使用
     *   2 → getCouponStatusClass 返回 'expired' → 置灰，文字：已过期
     *   注：前端还会用 isExpired(item.endTime) 补充判断，两者任一为 expired 即展示过期
     */
    private Integer useStatus;

    /**
     * 截止时间（前端 formatDate 展示 + isExpired 判断）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 领取时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime claimTime;

    /** 核销时间（useStatus=1 时有值） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime useTime;
}
