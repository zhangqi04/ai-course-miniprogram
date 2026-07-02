package com.aicourse.controller;

import com.aicourse.dto.export.UserExportVO;
import com.aicourse.dto.request.admin.UpdateLeadFollowRequest;
import com.aicourse.dto.request.admin.UpdateUserStatusRequest;
import com.aicourse.dto.response.LeadContactResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.UserInfoResponse;
import com.aicourse.entity.UserAction;
import com.aicourse.service.AdminMgmtService;
import com.alibaba.excel.EasyExcel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 管理端用户管理接口
 */
@RestController
@RequiredArgsConstructor
public class AdminUserMgmtController {

    private final AdminMgmtService adminMgmtService;

    /**
     * 用户列表（分页 + 关键字搜索 + 渠道过滤）
     * GET /api/admin/users?page=1&size=20&keyword=xxx&channel=bilibili
     */
    @GetMapping("/api/admin/users")
    public Result<PageResult<UserInfoResponse>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String channel) {
        return Result.ok(adminMgmtService.listUsers(page, size, keyword, channel));
    }

    /**
     * 修改用户状态（启用/禁用）
     * PUT /api/admin/users/{id}/status
     */
    @PutMapping("/api/admin/users/{id}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest req) {
        adminMgmtService.updateUserStatus(id, req.getStatus());
        return Result.ok();
    }

    /**
     * 导出用户列表 Excel
     * GET /api/admin/users/export?keyword=xxx&channel=bilibili
     */
    @GetMapping("/api/admin/users/export")
    public void exportUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String channel,
            HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=users.xlsx");
        List<UserExportVO> data = adminMgmtService.exportUsers(keyword, channel);
        EasyExcel.write(response.getOutputStream(), UserExportVO.class).sheet("用户列表").doWrite(data);
    }

    /**
     * 线索列表（来自 lead_contact 表，分页 + 渠道/跟进状态过滤）
     * GET /api/admin/leads?page=1&size=20&channel=bilibili&followStatus=0
     */
    @GetMapping("/api/admin/leads")
    public Result<PageResult<LeadContactResponse>> listLeads(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) Integer followStatus) {
        return Result.ok(adminMgmtService.listLeads(page, size, channel, followStatus));
    }

    /**
     * 更新线索跟进状态
     * PUT /api/admin/leads/{id}/follow
     */
    @PutMapping("/api/admin/leads/{id}/follow")
    public Result<Void> updateLeadFollow(
            @PathVariable Long id,
            @RequestBody UpdateLeadFollowRequest req) {
        adminMgmtService.updateLeadFollow(id, req.getFollowStatus(), req.getFollowRemark());
        return Result.ok();
    }

    /**
     * 导出线索 Excel
     * GET /api/admin/leads/export?channel=bilibili&followStatus=0
     */
    @GetMapping("/api/admin/leads/export")
    public void exportLeads(
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) Integer followStatus,
            HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment;filename=leads.xlsx");
        List<UserExportVO> data = adminMgmtService.exportLeads(channel, followStatus);
        EasyExcel.write(response.getOutputStream(), UserExportVO.class).sheet("线索列表").doWrite(data);
    }

    /**
     * 行为埋点列表（分页 + 类型/渠道过滤）
     * GET /api/admin/actions?page=1&size=30&actionType=click_buy&channel=bilibili
     */
    @GetMapping("/api/admin/actions")
    public Result<PageResult<UserAction>> listActions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String channel) {
        return Result.ok(adminMgmtService.listActions(page, size, actionType, channel));
    }
}
