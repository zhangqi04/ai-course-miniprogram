package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体 - 对应 order 表
 * 本项目订单为"购买跳转记录"：
 * 用户在小程序内完成优惠核算后，后端生成订单 + 返回跳转链接（小鹅通），
 * 实际支付在第三方平台完成。
 */
@Data
@TableName("`order`")   // order 是 MySQL 保留字，需反引号
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号（唯一，格式：yyyyMMddHHmmss + userId后4位 + 随机4位） */
    private String orderNo;

    /** 用户 ID */
    private Long userId;

    /** 课程配置 ID（关联 course_config） */
    private Long courseId;

    /** 优惠券模板 ID（可为 null） */
    private Long couponId;

    /** 用户优惠券记录 ID（user_coupon.id = claimId，可为 null） */
    private Long userCouponId;

    /** 课程原价（下单时快照，防止课程价格变动后订单金额变化） */
    private BigDecimal originalPrice;

    /** 优惠减免金额（无券则为 0.00） */
    private BigDecimal discountAmount;

    /** 实付金额 = originalPrice - discountAmount */
    private BigDecimal finalPrice;

    /** 用户填写的手机号（选填，来自前端 remark 解析） */
    private String phone;

    /** 用户填写的微信号（选填，来自前端 remark 解析） */
    private String wechatId;

    /** 来源渠道（request.js 自动附加） */
    private String channel;

    /** 备注信息（前端传入：phone:xxx, wechat:xxx） */
    private String remark;

    /**
     * 订单状态：
     * 0 = 待处理（created，等待用户跳转外部平台）
     * 1 = 已跳转（targetUrl 已下发给前端）
     * 2 = 已取消
     */
    private Integer status;

    /** 返回给前端的购买跳转链接（来自 course_config.target_url） */
    private String targetUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
