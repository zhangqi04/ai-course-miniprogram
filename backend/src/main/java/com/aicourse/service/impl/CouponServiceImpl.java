package com.aicourse.service.impl;

import com.aicourse.common.exception.BusinessException;
import com.aicourse.dto.request.ClaimCouponRequest;
import com.aicourse.dto.response.CouponResponse;
import com.aicourse.dto.response.UserCouponResponse;
import com.aicourse.entity.Coupon;
import com.aicourse.entity.UserCoupon;
import com.aicourse.mapper.CouponMapper;
import com.aicourse.mapper.UserCouponMapper;
import com.aicourse.service.CouponService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 优惠券业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    // ================================================================
    // 1. 可用优惠券列表
    // ================================================================

    @Override
    public List<CouponResponse> getCoupons(Long userId) {
        // 查询所有上架且在有效期内的券模板
        LocalDateTime now = LocalDateTime.now();
        List<Coupon> coupons = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 1)
                        // startTime 为空或 <= now
                        .and(w -> w.isNull(Coupon::getStartTime)
                                .or().le(Coupon::getStartTime, now))
                        // endTime 为空或 > now（未过期）
                        .and(w -> w.isNull(Coupon::getEndTime)
                                .or().gt(Coupon::getEndTime, now))
                        .orderByAsc(Coupon::getId)
        );

        if (coupons.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取当前用户已领取的券 ID 集合（used for "claimed" flag）
        Set<Long> claimedCouponIds = getUserClaimedCouponIds(userId);

        return coupons.stream()
                .map(c -> toCouponResponse(c, claimedCouponIds.contains(c.getId())))
                .collect(Collectors.toList());
    }

    // ================================================================
    // 2. 领取优惠券
    // ================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserCouponResponse claimCoupon(Long userId, ClaimCouponRequest request) {
        Long couponId = request.getCouponId();

        // 2-1. 查询券模板
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new BusinessException(404, "优惠券不存在或已停用");
        }

        // 2-2. 有效期校验
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BusinessException(400, "优惠券领取活动尚未开始");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(400, "优惠券已过期，无法领取");
        }

        // 2-3. 重复领取检查（提前查询，减少 DuplicateKeyException 概率）
        Long existCount = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId)
        );
        if (existCount > 0) {
            throw new BusinessException(400, "您已领取过该优惠券");
        }

        // 2-4. 原子扣减 remain_count（不限量券 remainCount=NULL 直接跳过扣减）
        if (coupon.getTotalCount() != null && coupon.getTotalCount() != -1) {
            // 有限量：通过数据库行锁原子扣减，返回0表示已领完
            int affected = couponMapper.atomicClaim(couponId);
            if (affected == 0) {
                throw new BusinessException(400, "优惠券已被抢完，手速太慢啦~");
            }
        } else {
            // 不限量：只累加 claimedCount
            couponMapper.atomicClaim(couponId);
        }

        // 2-5. 插入 user_coupon 记录（uk_user_coupon 兜底防并发重复）
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setUseStatus(0);
        userCoupon.setClaimTime(now);
        try {
            userCouponMapper.insert(userCoupon);
        } catch (DuplicateKeyException e) {
            // 极端并发下唯一索引触发，回滚后提示已领取
            throw new BusinessException(400, "您已领取过该优惠券");
        }

        log.info("[优惠券领取] userId={}, couponId={}, claimId={}", userId, couponId, userCoupon.getId());

        // 重新查最新 remain_count（原子扣减后可能已变化）
        coupon = couponMapper.selectById(couponId);
        return toUserCouponResponse(userCoupon, coupon);
    }

    // ================================================================
    // 3. 我的优惠券（支持 status 过滤）
    // ================================================================

    @Override
    public List<UserCouponResponse> getMyCoupons(Long userId, String status) {
        // 查询用户全部领取记录
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .orderByDesc(UserCoupon::getClaimTime)
        );
        if (userCoupons.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询关联券模板
        List<Long> couponIds = userCoupons.stream()
                .map(UserCoupon::getCouponId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Coupon> couponMap = couponMapper.selectBatchIds(couponIds)
                .stream()
                .collect(Collectors.toMap(Coupon::getId, c -> c));

        LocalDateTime now = LocalDateTime.now();

        return userCoupons.stream()
                .map(uc -> {
                    Coupon coupon = couponMap.get(uc.getCouponId());
                    if (coupon == null) return null;
                    return toUserCouponResponse(uc, coupon);
                })
                .filter(resp -> resp != null && matchStatus(resp, status, now))
                .collect(Collectors.toList());
    }

    // ================================================================
    // 4. 下单前校验优惠券（供 OrderService 调用）
    // ================================================================

    @Override
    public UserCoupon validateCoupon(Long userId, Long couponId) {
        // 4-1. 查找用户持有的该券
        UserCoupon userCoupon = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId)
        );
        if (userCoupon == null) {
            throw new BusinessException(400, "您未持有该优惠券");
        }
        if (userCoupon.getUseStatus() == 1) {
            throw new BusinessException(400, "该优惠券已使用");
        }
        if (userCoupon.getUseStatus() == 2) {
            throw new BusinessException(400, "该优惠券已过期");
        }

        // 4-2. 校验券模板
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            throw new BusinessException(400, "优惠券已下架");
        }
        if (coupon.getEndTime() != null && LocalDateTime.now().isAfter(coupon.getEndTime())) {
            throw new BusinessException(400, "优惠券已过期");
        }

        return userCoupon;
    }

    // ================================================================
    // 5. 核销优惠券（供 OrderService 在创建订单后调用）
    // ================================================================

    @Override
    public void useCoupon(Long userId, Long couponId, Long orderId) {
        int affected = userCouponMapper.useCoupon(userId, couponId, orderId);
        if (affected == 0) {
            // 理论上不应发生（validateCoupon 已前置校验），记录告警日志
            log.warn("[优惠券核销] 核销失败 userId={}, couponId={}, orderId={}",
                    userId, couponId, orderId);
            throw new BusinessException(400, "优惠券核销失败，可能已被使用");
        }
        log.info("[优惠券核销] 成功 userId={}, couponId={}, orderId={}", userId, couponId, orderId);
    }

    // ================================================================
    // 6. 计算优惠金额（对齐前端 buy/index.vue discountAmount 逻辑）
    // ================================================================

    @Override
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal originalPrice) {
        if (coupon == null || originalPrice == null || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount;
        if ("fixed".equals(coupon.getType())) {
            // 固定减元：直接取 coupon.value，不超过原价
            discount = coupon.getValue().min(originalPrice);
        } else {
            // 折扣：discount = price * (1 - value)
            // 前端：const discount = basePrice * (1 - c.value)
            BigDecimal discountRate = BigDecimal.ONE.subtract(coupon.getValue());
            discount = originalPrice.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
            // 折扣上限
            if (coupon.getMaxAmount() != null && discount.compareTo(coupon.getMaxAmount()) > 0) {
                discount = coupon.getMaxAmount();
            }
        }

        // 优惠金额不能为负
        return discount.max(BigDecimal.ZERO);
    }

    @Override
    public Coupon getCouponById(Long couponId) {
        return couponMapper.selectById(couponId);
    }

    // ================================================================
    // 私有方法
    // ================================================================

    /**
     * 获取用户已领取的优惠券模板 ID 集合
     */
    private Set<Long> getUserClaimedCouponIds(Long userId) {
        if (userId == null) return Collections.emptySet();
        List<UserCoupon> records = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId)
        );
        return records.stream().map(UserCoupon::getCouponId).collect(Collectors.toSet());
    }

    /**
     * status 过滤逻辑，对齐前端 getCouponStatusClass：
     *   'unused'  → useStatus=0 且 endTime > now（可用状态）
     *   'used'    → useStatus=1
     *   'expired' → useStatus=2 或 (useStatus=0 且 endTime < now)
     *   'all'     → 全部
     */
    private boolean matchStatus(UserCouponResponse resp, String status, LocalDateTime now) {
        if ("all".equals(status) || status == null) {
            return true;
        }
        boolean isTimeExpired = resp.getEndTime() != null && resp.getEndTime().isBefore(now);

        switch (status) {
            case "unused":
                // 可用：未使用且未过期（buy/index.vue 下单选券时使用）
                return resp.getUseStatus() == 0 && !isTimeExpired;
            case "used":
                return resp.getUseStatus() == 1;
            case "expired":
                // 过期：状态=2 或 时间已过（对齐前端 getCouponStatusClass 的 isExpired 补充判断）
                return resp.getUseStatus() == 2 || (resp.getUseStatus() == 0 && isTimeExpired);
            default:
                return true;
        }
    }

    /**
     * Coupon → CouponResponse（可用券列表）
     */
    private CouponResponse toCouponResponse(Coupon coupon, boolean claimed) {
        // remainCount：不限量时返回 null（前端 v-if="item.remainCount !== undefined" 不显示）
        Integer remainCount = null;
        if (coupon.getTotalCount() != null && coupon.getTotalCount() != -1) {
            remainCount = coupon.getRemainCount() != null ? coupon.getRemainCount() : 0;
        }

        return CouponResponse.builder()
                .id(coupon.getId())
                .name(coupon.getName())
                .type(coupon.getType())
                .value(coupon.getValue())
                .maxAmount(coupon.getMaxAmount())
                .description(coupon.getDescription())
                .remainCount(remainCount)
                .startTime(coupon.getStartTime())
                .endTime(coupon.getEndTime())
                .claimed(claimed)
                .build();
    }

    /**
     * UserCoupon + Coupon → UserCouponResponse（我的券包）
     */
    private UserCouponResponse toUserCouponResponse(UserCoupon uc, Coupon coupon) {
        return UserCouponResponse.builder()
                .claimId(uc.getId())
                .id(coupon.getId())
                .name(coupon.getName())
                .type(coupon.getType())
                .value(coupon.getValue())
                .maxAmount(coupon.getMaxAmount())
                .description(coupon.getDescription())
                .useStatus(uc.getUseStatus())
                .endTime(coupon.getEndTime())
                .claimTime(uc.getClaimTime())
                .useTime(uc.getUseTime())
                .build();
    }
}
