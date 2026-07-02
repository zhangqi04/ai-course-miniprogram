package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.CreateOrderRequest;
import com.aicourse.dto.response.OrderDetailResponse;
import com.aicourse.dto.response.OrderResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.Result;
import com.aicourse.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单接口
 * <p>
 * 对齐前端 api/order.js：
 *   POST /api/order/create     - 创建订单（下单入口）
 *   GET  /api/orders/my        - 我的订单列表（分页，全局统一格式）
 */
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单（购买跳转记录）
     * <p>
     * 对齐前端：post('/api/order/create', { couponId, channel, remark })
     * <p>
     * 完整事务：
     * 1. 获取课程价格快照
     * 2. 验证并计算优惠券折扣
     * 3. INSERT order
     * 4. UPDATE user_coupon.use_status = 1（原子核销）
     * <p>
     * 返回：{ orderNo, targetUrl, finalPrice, discountAmount }
     * 前端根据 res.targetUrl 决定跳转方式（小程序跳转 or 复制链接）
     */
    @PostMapping("/api/order/create")
    public Result<OrderResponse> createOrder(
            @RequestBody CreateOrderRequest request,
            @RequestParam(value = "channel", defaultValue = "") String channel) {
        Long userId = UserContext.getUserId();
        OrderResponse resp = orderService.createOrder(userId, request, channel);
        return Result.ok(resp);
    }

    /**
     * 我的订单列表（分页）
     * <p>
     * 返回格式与全局统一：
     * { "code":200, "data":{ "records":[], "total":0, "page":1, "size":10 } }
     */
    @GetMapping("/api/orders/my")
    public Result<PageResult<OrderDetailResponse>> getMyOrders(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Long userId = UserContext.getUserId();
        PageResult<OrderDetailResponse> result = orderService.getMyOrders(userId, page, size);
        return Result.ok(result);
    }
}
