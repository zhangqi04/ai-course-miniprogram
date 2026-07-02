package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 新增/更新优惠券请求
 */
@Data
public class SaveCouponRequest {

    @NotBlank(message = "优惠券名称不能为空")
    private String name;

    /** fixed=满减 percent=折扣 */
    @NotBlank(message = "券类型不能为空")
    private String type;

    @NotNull(message = "券面值不能为空")
    private BigDecimal value;

    /** 折扣券最高优惠上限，null=不限 */
    private BigDecimal maxAmount;

    private String description;

    /** 发放总量，-1=不限量 */
    private Integer totalCount;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    /** 1=启用 0=停用 */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
