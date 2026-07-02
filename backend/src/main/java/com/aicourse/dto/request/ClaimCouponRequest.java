package com.aicourse.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 领取优惠券请求
 * 对齐前端：post('/api/coupons/claim', { couponId })
 */
@Data
public class ClaimCouponRequest {

    /** 优惠券模板 ID */
    @NotNull(message = "couponId 不能为空")
    private Long couponId;
}
