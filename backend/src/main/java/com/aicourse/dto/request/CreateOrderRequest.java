package com.aicourse.dto.request;

import lombok.Data;

/**
 * 创建订单请求体
 * 对齐前端 buy/index.vue handleBuy()：
 * <pre>
 *   await createOrder({
 *     couponId: selectedCoupon.value?.id || null,   // 优惠券模板 ID（可为 null）
 *     channel:  uni.getStorageSync('channel') || '',
 *     remark:   `phone:${phone}, wechat:${wechatId}`
 *   })
 * </pre>
 */
@Data
public class CreateOrderRequest {

    /**
     * 优惠券模板 ID（可为 null，表示不使用优惠券）
     * 对应前端 selectedCoupon.value?.id
     */
    private Long couponId;

    /** 渠道来源（request.js 同时也会附加到 query param，二者取其一） */
    private String channel;

    /**
     * 备注（前端拼接：phone:xxx, wechat:xxx）
     * 后端解析存储到 order.phone / order.wechat_id
     */
    private String remark;
}
