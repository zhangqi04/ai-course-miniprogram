package com.aicourse.service;

import com.aicourse.dto.request.CreateOrderRequest;
import com.aicourse.dto.response.OrderDetailResponse;
import com.aicourse.dto.response.OrderResponse;
import com.aicourse.dto.response.PageResult;

/**
 * 订单业务接口
 */
public interface OrderService {

    /**
     * 创建订单（购买跳转记录）
     * 对齐前端：post('/api/order/create', { couponId, channel, remark })
     * <p>
     * 完整流程：
     * 1. 获取当前生效的课程配置（价格快照）
     * 2. couponId != null → validateCoupon + calculateDiscount
     * 3. finalPrice = max(0, originalPrice - discountAmount)
     * 4. 生成订单号，INSERT order 记录
     * 5. couponId != null → useCoupon（useStatus 0→1，记录 orderId）
     * 6. 返回 { orderNo, targetUrl, finalPrice, discountAmount }
     *
     * @param userId  当前登录用户 ID
     * @param request 下单请求体
     * @param channel query param 中的渠道（request.js 自动附加）
     * @return OrderResponse
     */
    OrderResponse createOrder(Long userId, CreateOrderRequest request, String channel);

    /**
     * 分页查询我的订单列表
     * 格式与全局 PageResult 统一：{ records:[], total, page, size }
     *
     * @param userId 当前用户 ID
     * @param page   页码（从 1 开始）
     * @param size   每页条数
     * @return 分页订单列表
     */
    PageResult<OrderDetailResponse> getMyOrders(Long userId, int page, int size);
}
