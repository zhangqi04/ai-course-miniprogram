package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 课程配置响应
 * 对齐前端消费字段：
 *   buy/index.vue：courseInfo.courseName / courseInfo.courseDesc / courseInfo.price / courseInfo.originalPrice
 *   index.vue：courseConfig.price / courseConfig.originalPrice
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseConfigResponse {

    private Long id;
    private String courseName;
    private String courseDesc;
    private BigDecimal price;
    private BigDecimal originalPrice;
    /** 购买跳转链接（下单时由 OrderService 从此获取） */
    private String targetUrl;
}
