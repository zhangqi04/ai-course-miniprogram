package com.aicourse.service.impl;

import com.aicourse.common.exception.BusinessException;
import com.aicourse.common.util.OrderNoUtil;
import com.aicourse.dto.request.CreateOrderRequest;
import com.aicourse.dto.response.OrderDetailResponse;
import com.aicourse.dto.response.OrderResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.entity.Coupon;
import com.aicourse.entity.CourseConfig;
import com.aicourse.entity.Order;
import com.aicourse.entity.UserCoupon;
import com.aicourse.mapper.OrderMapper;
import com.aicourse.service.CouponService;
import com.aicourse.service.CourseService;
import com.aicourse.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 订单业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper       orderMapper;
    private final CourseService     courseService;
    private final CouponService     couponService;

    // 从 remark 字段解析手机号和微信号
    // 前端格式：phone:138xxxx8888, wechat:myWxId
    private static final Pattern PHONE_PATTERN  = Pattern.compile("phone:([^,\\s]*)");
    private static final Pattern WECHAT_PATTERN = Pattern.compile("wechat:([^,\\s]*)");

    // ================================================================
    // 1. 创建订单
    // ================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(Long userId, CreateOrderRequest request, String channel) {

        // ---- Step 1：获取当前生效课程配置（价格快照）----
        CourseConfig courseConfig = courseService.getActiveCourseConfig();
        if (courseConfig == null) {
            throw new BusinessException(404, "课程信息未配置，请联系客服");
        }
        BigDecimal originalPrice = courseConfig.getPrice();

        // ---- Step 2：优惠券处理 ----
        BigDecimal discountAmount = BigDecimal.ZERO;
        Long couponId      = request.getCouponId();
        Long userCouponId  = null;

        if (couponId != null) {
            // 2-1. 前置校验（持有 + 未使用 + 未过期）
            UserCoupon userCoupon = couponService.validateCoupon(userId, couponId);
            userCouponId = userCoupon.getId();

            // 2-2. 计算优惠金额（对齐前端 buy/index.vue discountAmount 逻辑）
            Coupon coupon = couponService.getCouponById(couponId);
            discountAmount = couponService.calculateDiscount(coupon, originalPrice);
        }

        // ---- Step 3：计算实付金额 ----
        BigDecimal finalPrice = originalPrice.subtract(discountAmount)
                .max(BigDecimal.ZERO);   // 不能为负

        // ---- Step 4：生成订单号（格式：yyyyMMddHHmmss + userId后4位 + 随机4位）----
        String orderNo = OrderNoUtil.generate(userId);

        // ---- Step 5：解析 remark 中的手机号 & 微信号 ----
        String phone   = extractField(request.getRemark(), PHONE_PATTERN);
        String wechatId = extractField(request.getRemark(), WECHAT_PATTERN);

        // 渠道：优先取 request body 中的 channel，其次取 query param
        String finalChannel = StringUtils.hasText(request.getChannel())
                ? request.getChannel()
                : (StringUtils.hasText(channel) ? channel : "");

        // ---- Step 6：INSERT order ----
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setCourseId(courseConfig.getId());
        order.setCouponId(couponId);
        order.setUserCouponId(userCouponId);
        order.setOriginalPrice(originalPrice);
        order.setDiscountAmount(discountAmount);
        order.setFinalPrice(finalPrice);
        order.setPhone(phone);
        order.setWechatId(wechatId);
        order.setChannel(finalChannel);
        order.setRemark(request.getRemark());
        order.setStatus(1);                          // 1 = 已下发跳转链接
        order.setTargetUrl(courseConfig.getTargetUrl());
        orderMapper.insert(order);

        log.info("[下单] userId={}, orderNo={}, originalPrice={}, discount={}, finalPrice={}",
                userId, orderNo, originalPrice, discountAmount, finalPrice);

        // ---- Step 7：核销优惠券（useStatus 0→1，记录 orderId）----
        if (couponId != null) {
            couponService.useCoupon(userId, couponId, order.getId());
            log.info("[优惠券核销] userId={}, couponId={}, orderId={}", userId, couponId, order.getId());
        }

        // ---- Step 8：返回结果（对齐前端 res.orderNo / res.targetUrl）----
        return OrderResponse.builder()
                .orderNo(orderNo)
                .targetUrl(courseConfig.getTargetUrl())
                .finalPrice(finalPrice)
                .discountAmount(discountAmount)
                .build();
    }

    // ================================================================
    // 2. 我的订单列表（分页，格式与全局 PageResult 统一）
    // ================================================================

    @Override
    public PageResult<OrderDetailResponse> getMyOrders(Long userId, int page, int size) {
        page = Math.max(1, page);
        size = Math.min(Math.max(1, size), 50);

        Page<Order> pageParam = new Page<>(page, size);
        Page<Order> result = orderMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .orderByDesc(Order::getCreatedAt)
        );

        // 批量获取课程名称（此项目中一般只有一个课程，直接从 courseConfig 取）
        CourseConfig courseConfig = courseService.getActiveCourseConfig();
        String courseName = courseConfig != null ? courseConfig.getCourseName() : "";

        List<OrderDetailResponse> records = result.getRecords().stream()
                .map(o -> toOrderDetailResponse(o, courseName))
                .collect(Collectors.toList());

        return PageResult.of(records, result.getTotal(), page, size);
    }

    // ================================================================
    // 私有方法
    // ================================================================

    /** 正则提取 remark 中的字段值 */
    private String extractField(String remark, Pattern pattern) {
        if (!StringUtils.hasText(remark)) return null;
        Matcher m = pattern.matcher(remark);
        if (m.find()) {
            String val = m.group(1).trim();
            return StringUtils.hasText(val) ? val : null;
        }
        return null;
    }

    /** Order 实体 → OrderDetailResponse DTO */
    private OrderDetailResponse toOrderDetailResponse(Order order, String courseName) {
        return OrderDetailResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .courseName(courseName)
                .originalPrice(order.getOriginalPrice())
                .discountAmount(order.getDiscountAmount())
                .finalPrice(order.getFinalPrice())
                .status(order.getStatus())
                .targetUrl(order.getTargetUrl())
                .channel(order.getChannel())
                .remark(order.getRemark())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
