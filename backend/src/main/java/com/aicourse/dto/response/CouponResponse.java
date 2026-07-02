package com.aicourse.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 可用优惠券列表响应
 * 对齐前端 claim.vue 中 availableCoupons 每一项的消费字段：
 * <pre>
 *   item.id           → 优惠券模板 ID（领取时传给后端）
 *   item.type         → 'fixed' | 'percent'
 *   item.value        → fixed:金额  percent:折扣率(如0.8=8折)
 *   item.name         → 名称（红色区域展示）
 *   item.description  → 使用说明
 *   item.remainCount  → 剩余张数（undefined时不显示）
 *   item.endTime      → 截止时间字符串（isExpired / formatDate 使用）
 *   item.claimed      → 当前用户是否已领取（控制按钮状态）
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {

    /** 优惠券模板 ID */
    private Long id;

    /** 名称 */
    private String name;

    /**
     * 类型：fixed / percent
     * 前端：item.type === 'fixed' ? '¥' + item.value : (item.value*100) + '%'
     */
    private String type;

    /**
     * 面值
     * fixed:   减免金额（元），如 200.00
     * percent: 折扣率，如 0.80（前端显示为 80% OFF）
     */
    private BigDecimal value;

    /**
     * 折扣上限（元），仅 percent 类型有值
     * 前端：Math.min(discount, c.maxAmount || discount)
     */
    private BigDecimal maxAmount;

    /** 使用说明 */
    private String description;

    /**
     * 剩余张数（-1=不限量时为 null，前端 v-if 判断是否显示）
     */
    private Integer remainCount;

    /** 领取开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 截止时间（前端 isExpired / formatDate 使用）
     * 格式：yyyy-MM-dd HH:mm:ss，前端 replace(/-/g,'/') 后 new Date()
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 当前用户是否已领取
     * 前端：:disabled="item.claimed || isExpired(item)"
     *       按钮文字：item.claimed ? '已领取' : isExpired(item) ? '已过期' : '立即领取'
     */
    private Boolean claimed;
}
