package com.aicourse.controller;

import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.admin.DashboardResponse;
import com.aicourse.service.AdminMgmtService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端数据概览接口
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminMgmtService adminMgmtService;

    /**
     * 获取数据概览
     * GET /api/admin/dashboard
     */
    @GetMapping("/dashboard")
    public Result<DashboardResponse> getDashboard() {
        return Result.ok(adminMgmtService.getDashboard());
    }
}
