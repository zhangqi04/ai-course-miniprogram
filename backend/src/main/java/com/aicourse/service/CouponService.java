package com.aicourse.service;

import com.aicourse.dto.request.ClaimCouponRequest;
import com.aicourse.dto.response.CouponResponse;
import com.aicourse.dto.response.UserCouponResponse;
import com.aicourse.entity.Coupon;
import com.aicourse.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券业务接口
 */
public interface CouponService {

    /**
     * 获取可用优惠券列表
     * 对齐前端：get('/api/coupons')
     * <p>
     * 返回所有 status=1 且在有效期内的券，并标记当前用户是否已领取（claimed 字段）
     *
     * @param userId 当前用户 ID
     * @return 优惠券列表（含 claimed 标记）
     */
    List<CouponResponse> getCoupons(Long userId);

    /**
     * 领取优惠券
     * 对齐前端：post('/api/coupons/claim', { couponId })
     * <p>
     * 流程：校验 → 检查重复 → 原子扣减 remain_count → 插入 user_coupon
     *
     * @param userId  当前用户 ID
     * @param request { couponId }
     * @return 领取成功后的用户券信息
     */
    UserCouponResponse claimCoupon(Long userId, ClaimCouponRequest request);

    /**
     * 获取我的优惠券（支持 status 过滤）
     * 对齐前端：get('/api/coupons/my', { status })
     * <p>
     * status 枚举：
     *   all     → 全部
     *   unused  → useStatus=0 且未过期（buy/index.vue 下单时调用）
     *   used    → useStatus=1
     *   expired → useStatus=2 或 endTime < now
     *
     * @param userId 当前用户 ID
     * @param status 过滤条件
     * @return 用户券包列表（claimId / useStatus / endTime 严格对齐前端）
     */
    List<UserCouponResponse> getMyCoupons(Long userId, String status);

    /**
     * 下单前校验并获取优惠券（供 OrderService 调用）
     * <p>
     * 校验：用户持有该券 → useStatus=0 → 券模板有效且未过期
     *
     * @param userId   当前用户 ID
     * @param couponId 优惠券模板 ID（前端 createOrder 传入）
     * @return 校验通过的 UserCoupon 记录
     * @throws com.aicourse.common.exception.BusinessException 校验失败时
     */
    UserCoupon validateCoupon(Long userId, Long couponId);

    /**
     * 核销优惠券（供 OrderService 在下单成功后调用）
     * <p>
     * 原子操作：useStatus 0→1，记录 useTime 和 orderId
     *
     * @param userId   用户 ID
     * @param couponId 优惠券模板 ID
     * @param orderId  关联订单 ID
     */
    void useCoupon(Long userId, Long couponId, Long orderId);

    /**
     * 计算优惠金额（供 OrderService 调用）
     * <p>
     * 对齐前端 buy/index.vue discountAmount 计算逻辑：
     *   fixed:   discount = coupon.value
     *   percent: discount = min(price * (1 - coupon.value), coupon.maxAmount || ∞)
     *
     * @param coupon        优惠券模板
     * @param originalPrice 课程原价
     * @return 优惠金额（元）
     */
    BigDecimal calculateDiscount(Coupon coupon, BigDecimal originalPrice);

    /**
     * 根据 ID 查询优惠券模板（供 OrderService 调用）
     */
    Coupon getCouponById(Long couponId);
}
