package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.ClaimCouponRequest;
import com.aicourse.dto.response.CouponResponse;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.UserCouponResponse;
import com.aicourse.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 优惠券接口
 * <p>
 * 对齐前端 api/coupon.js 全部接口：
 *   GET  /api/coupons           - 可用优惠券列表（含当前用户已领标记）
 *   POST /api/coupons/claim     - 领取优惠券
 *   GET  /api/coupons/my        - 我的优惠券（支持 status 过滤）
 */
@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /**
     * 获取可用优惠券列表
     * <p>
     * 对齐前端：get('/api/coupons')
     * 返回所有上架且在有效期内的券，带 claimed 标记（当前用户是否已领）
     * <p>
     * 前端 claim.vue 消费字段：
     *   item.id / item.type / item.value / item.name / item.description
     *   item.remainCount / item.endTime / item.claimed
     */
    @GetMapping
    public Result<List<CouponResponse>> getCoupons() {
        Long userId = UserContext.getUserId();
        List<CouponResponse> list = couponService.getCoupons(userId);
        return Result.ok(list);
    }

    /**
     * 领取优惠券
     * <p>
     * 对齐前端：post('/api/coupons/claim', { couponId })
     * 领取成功后前端弹出 CouponPopup 弹窗，并刷新我的券包
     * <p>
     * 核心保障：
     *   - 唯一索引（uk_user_coupon）防重复领取
     *   - 数据库行锁原子扣减 remain_count 防超发
     */
    @PostMapping("/claim")
    public Result<UserCouponResponse> claimCoupon(
            @Valid @RequestBody ClaimCouponRequest request) {
        Long userId = UserContext.getUserId();
        UserCouponResponse resp = couponService.claimCoupon(userId, request);
        return Result.ok(resp);
    }

    /**
     * 获取我的优惠券（券包）
     * <p>
     * 对齐前端：get('/api/coupons/my', { status })
     * <p>
     * status 参数：
     *   all     → 全部（默认，claim.vue 初始化时调用）
     *   unused  → 可用（buy/index.vue 下单选券时调用）
     *   used    → 已使用
     *   expired → 已过期
     * <p>
     * 前端 claim.vue 消费字段：claimId / type / value / name / useStatus / endTime
     * 前端 buy/index.vue 消费字段：claimId / id / type / value / name / maxAmount
     */
    @GetMapping("/my")
    public Result<List<UserCouponResponse>> getMyCoupons(
            @RequestParam(value = "status", defaultValue = "all") String status) {
        Long userId = UserContext.getUserId();
        List<UserCouponResponse> list = couponService.getMyCoupons(userId, status);
        return Result.ok(list);
    }
}
