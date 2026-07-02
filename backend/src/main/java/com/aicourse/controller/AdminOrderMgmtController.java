package com.aicourse.controller;

import com.aicourse.dto.export.OrderExportVO;
import com.aicourse.dto.response.OrderDetailResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.Result;
import com.aicourse.service.AdminMgmtService;
import com.alibaba.excel.EasyExcel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 管理端订单管理接口
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderMgmtController {

    private final AdminMgmtService adminMgmtService;

    /**
     * 订单列表（分页 + 渠道过滤）
     * GET /api/admin/orders?page=1&size=20&channel=wechat
     */
    @GetMapping
    public Result<PageResult<OrderDetailResponse>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String channel) {
        return Result.ok(adminMgmtService.listOrders(page, size, channel));
    }

    /**
     * 导出订单 Excel
     * GET /api/admin/orders/export?channel=bilibili
     */
    @GetMapping("/export")
    public void exportOrders(
            @RequestParam(required = false) String channel,
            HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=orders.xlsx");
        List<OrderExportVO> data = adminMgmtService.exportOrders(channel);
        EasyExcel.write(response.getOutputStream(), OrderExportVO.class).sheet("订单列表").doWrite(data);
    }
}
