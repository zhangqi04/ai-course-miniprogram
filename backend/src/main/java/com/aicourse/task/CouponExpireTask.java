package com.aicourse.task;

import com.aicourse.entity.Coupon;
import com.aicourse.entity.UserCoupon;
import com.aicourse.mapper.CouponMapper;
import com.aicourse.mapper.UserCouponMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券定时任务
 * <p>
 * 每小时执行一次：
 *   1. 将 endTime 已过期的 coupon 模板 status 置 0（停止新领取）
 *   2. 将持有「已过期模板」且 useStatus=0 的 user_coupon 置 2（expired）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CouponExpireTask {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    /**
     * 每小时执行一次（cron: 0 0 * * * *）
     */
    @Scheduled(cron = "0 0 * * * *")
    public void expireCoupons() {
        LocalDateTime now = LocalDateTime.now();

        // ---- 1. 过期优惠券模板 ----
        int couponCount = couponMapper.update(null,
                new LambdaUpdateWrapper<Coupon>()
                        .set(Coupon::getStatus, 0)
                        .eq(Coupon::getStatus, 1)
                        .isNotNull(Coupon::getEndTime)
                        .lt(Coupon::getEndTime, now));

        if (couponCount > 0) {
            log.info("[CouponExpireTask] 已过期优惠券模板 {} 条", couponCount);
        }

        // ---- 2. 过期用户持有券（useStatus=0 → 2） ----
        // 先查出所有已过期的模板 ID
        List<Long> expiredCouponIds = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 0)
                        .isNotNull(Coupon::getEndTime)
                        .lt(Coupon::getEndTime, now)
                        .select(Coupon::getId)
        ).stream().map(Coupon::getId).collect(Collectors.toList());

        if (!expiredCouponIds.isEmpty()) {
            int userCouponCount = userCouponMapper.update(null,
                    new LambdaUpdateWrapper<UserCoupon>()
                            .set(UserCoupon::getUseStatus, 2)
                            .eq(UserCoupon::getUseStatus, 0)
                            .in(UserCoupon::getCouponId, expiredCouponIds));
            if (userCouponCount > 0) {
                log.info("[CouponExpireTask] 已过期用户优惠券 {} 条", userCouponCount);
            }
        }
    }
}
