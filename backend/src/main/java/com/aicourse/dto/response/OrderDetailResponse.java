package com.aicourse.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表/详情响应
 * 用于 GET /api/orders/my 分页列表，格式与全局 PageResult 统一
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {

    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 课程名称（来自 course_config，快照不变） */
    private String courseName;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 实付金额 */
    private BigDecimal finalPrice;

    /**
     * 订单状态：0=待处理，1=已跳转，2=已取消
     */
    private Integer status;

    /** 购买跳转链接 */
    private String targetUrl;

    /** 来源渠道 */
    private String channel;

    /** 备注 */
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
