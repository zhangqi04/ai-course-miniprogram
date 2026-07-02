package com.aicourse.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建订单响应
 * 对齐前端 buy/index.vue：
 * <pre>
 *   const res = await createOrder(...)
 *   if (res.targetUrl) { ... }  // 判断跳转链接
 *   track('click_buy', { extra: { orderNo: res.orderNo, finalPrice: ... } })
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    /** 订单号（前端埋点用） */
    private String orderNo;

    /**
     * 购买跳转链接（小鹅通等第三方平台）
     * 前端判断是否包含 xiaoe-tech.com 决定跳转方式
     */
    private String targetUrl;

    /** 实付金额（前端展示确认用） */
    private BigDecimal finalPrice;

    /** 优惠减免金额（前端展示用） */
    private BigDecimal discountAmount;
}
