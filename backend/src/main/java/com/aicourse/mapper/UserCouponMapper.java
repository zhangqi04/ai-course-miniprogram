package com.aicourse.mapper;

import com.aicourse.entity.UserCoupon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户优惠券 Mapper
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    /**
     * 核销优惠券：将 useStatus 0→1，同时记录核销时间和订单ID
     * 条件包含 useStatus=0，保证幂等（已核销的不会被重复核销）
     * 返回受影响行数：0=核销失败（已使用/不存在），1=成功
     */
    @Update("UPDATE user_coupon " +
            "SET use_status = 1, use_time = NOW(), order_id = #{orderId} " +
            "WHERE user_id = #{userId} " +
            "  AND coupon_id = #{couponId} " +
            "  AND use_status = 0")
    int useCoupon(@Param("userId") Long userId,
                  @Param("couponId") Long couponId,
                  @Param("orderId") Long orderId);
}
