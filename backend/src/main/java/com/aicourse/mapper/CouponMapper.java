package com.aicourse.mapper;

import com.aicourse.entity.Coupon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 优惠券模板 Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 原子扣减 remain_count，同时累加 claimed_count
     * 条件：remain_count IS NULL（不限量）OR remain_count > 0（有余量）
     * 返回受影响行数：0 表示已领完，1 表示成功
     *
     * 此 SQL 利用数据库行锁保证高并发下不超发
     */
    @Update("UPDATE coupon " +
            "SET claimed_count = claimed_count + 1, " +
            "    remain_count  = CASE WHEN remain_count IS NOT NULL THEN remain_count - 1 ELSE NULL END " +
            "WHERE id = #{id} " +
            "  AND status = 1 " +
            "  AND (remain_count IS NULL OR remain_count > 0)")
    int atomicClaim(@Param("id") Long id);
}
