package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.SaveTrialRecordRequest;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.TrialLessonResponse;
import com.aicourse.dto.response.TrialRecordResponse;
import com.aicourse.service.TrialService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 试听课程 & 试听记录接口
 * <p>
 * 对齐前端 api/trial.js：
 *   GET  /api/trial-lessons          - 试听课列表（分页）
 *   GET  /api/trial-lessons/{id}     - 试听课详情
 * <p>
 * 扩展接口（前端 detail.vue 观看进度上报）：
 *   POST /api/trial-records          - 新增/更新试听记录
 *   GET  /api/trial-records/my       - 我的试听记录列表
 */
@RestController
@RequiredArgsConstructor
public class TrialController {

    private final TrialService trialService;

    // ----------------------------------------------------------------
    // 试听课程
    // ----------------------------------------------------------------

    /**
     * 获取试听课程列表（分页）
     * <p>
     * 对齐前端：get('/api/trial-lessons', { page, size })
     * 返回：{ "code":200, "data":{ "records":[], "total":0, "page":1, "size":20 } }
     * <p>
     * 列表字段：id/title/summary/coverImage/duration/sortOrder/lessonType
     * （videoUrl 和 externalLink 在列表中不返回，节省流量）
     */
    @GetMapping("/api/trial-lessons")
    public Result<PageResult<TrialLessonResponse>> listTrialLessons(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        PageResult<TrialLessonResponse> result = trialService.listTrialLessons(page, size);
        return Result.ok(result);
    }

    /**
     * 获取试听课程详情
     * <p>
     * 对齐前端：get('/api/trial-lessons/${id}')
     * 详情额外返回 videoUrl（视频播放地址）和 externalLink（小鹅通外链）
     */
    @GetMapping("/api/trial-lessons/{id}")
    public Result<TrialLessonResponse> getTrialLessonDetail(@PathVariable Long id) {
        TrialLessonResponse resp = trialService.getTrialLessonDetail(id);
        return Result.ok(resp);
    }

    // ----------------------------------------------------------------
    // 试听记录
    // ----------------------------------------------------------------

    /**
     * 新增或更新试听记录（预约 / 进度上报 / 完成）
     * <p>
     * 前端 detail.vue 三种场景调用：
     *   1. 进入详情页 → action=reserve，watchDuration=0
     *   2. 视频播放中，每15秒 → action=watching，watchDuration=当前秒数
     *   3. 视频播放完毕 → action=completed，watchDuration=总秒数
     * <p>
     * 后端保证幂等：同一用户同一课程只有一条记录，进度只升不降
     */
    @PostMapping("/api/trial-records")
    public Result<TrialRecordResponse> saveTrialRecord(
            @Valid @RequestBody SaveTrialRecordRequest request) {
        Long userId = UserContext.getUserId();
        TrialRecordResponse resp = trialService.saveTrialRecord(userId, request);
        return Result.ok(resp);
    }

    /**
     * 我的试听记录列表（按最近观看时间倒序）
     * <p>
     * 返回当前用户所有的试听记录，含课程标题/封面等基础信息
     */
    @GetMapping("/api/trial-records/my")
    public Result<List<TrialRecordResponse>> getMyTrialRecords() {
        Long userId = UserContext.getUserId();
        List<TrialRecordResponse> list = trialService.getMyTrialRecords(userId);
        return Result.ok(list);
    }
}
