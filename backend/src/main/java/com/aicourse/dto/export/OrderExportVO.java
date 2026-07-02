package com.aicourse.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单导出 Excel 数据对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderExportVO {

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("课程原价(元)")
    private BigDecimal originalPrice;

    @ExcelProperty("优惠金额(元)")
    private BigDecimal discountAmount;

    @ExcelProperty("实付金额(元)")
    private BigDecimal finalPrice;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("微信号")
    private String wechatId;

    @ExcelProperty("来源渠道")
    private String channel;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
