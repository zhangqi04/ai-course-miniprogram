package com.aicourse.controller;

import com.aicourse.dto.request.admin.SaveChapterRequest;
import com.aicourse.dto.request.admin.SaveTrialLessonRequest;
import com.aicourse.dto.response.CourseChapterResponse;
import com.aicourse.dto.response.CourseConfigResponse;
import com.aicourse.dto.response.LandingResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.TrialLessonResponse;
import com.aicourse.entity.CourseConfig;
import com.aicourse.entity.LandingConfig;
import com.aicourse.service.AdminMgmtService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理端课程内容接口（课程配置、章节、落地页、试听课）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCourseMgmtController {

    private final AdminMgmtService adminMgmtService;

    // ---- 课程配置 ----

    /**
     * 获取课程配置
     * GET /api/admin/course-config
     */
    @GetMapping("/course-config")
    public Result<CourseConfigResponse> getCourseConfig() {
        return Result.ok(adminMgmtService.getCourseConfig());
    }

    /**
     * 更新课程配置
     * PUT /api/admin/course-config/{id}
     */
    @PutMapping("/course-config/{id}")
    public Result<CourseConfigResponse> updateCourseConfig(
            @PathVariable Long id,
            @RequestBody CourseConfig req) {
        return Result.ok(adminMgmtService.updateCourseConfig(id, req));
    }

    // ---- 课程章节 ----

    /**
     * 章节列表
     * GET /api/admin/chapters?courseId=1
     */
    @GetMapping("/chapters")
    public Result<List<CourseChapterResponse>> listChapters(
            @RequestParam(required = false) Long courseId) {
        return Result.ok(adminMgmtService.listChapters(courseId));
    }

    /**
     * 新增章节
     * POST /api/admin/chapters
     */
    @PostMapping("/chapters")
    public Result<CourseChapterResponse> addChapter(@Valid @RequestBody SaveChapterRequest req) {
        return Result.ok(adminMgmtService.addChapter(req));
    }

    /**
     * 更新章节
     * PUT /api/admin/chapters/{id}
     */
    @PutMapping("/chapters/{id}")
    public Result<CourseChapterResponse> updateChapter(
            @PathVariable Long id,
            @Valid @RequestBody SaveChapterRequest req) {
        return Result.ok(adminMgmtService.updateChapter(id, req));
    }

    /**
     * 删除章节
     * DELETE /api/admin/chapters/{id}
     */
    @DeleteMapping("/chapters/{id}")
    public Result<Void> deleteChapter(@PathVariable Long id) {
        adminMgmtService.deleteChapter(id);
        return Result.ok();
    }

    // ---- 落地页配置 ----

    /**
     * 获取落地页配置
     * GET /api/admin/landing
     */
    @GetMapping("/landing")
    public Result<LandingResponse> getLanding() {
        return Result.ok(adminMgmtService.getLanding());
    }

    /**
     * 更新落地页配置
     * PUT /api/admin/landing/{id}
     */
    @PutMapping("/landing/{id}")
    public Result<LandingResponse> updateLanding(
            @PathVariable Long id,
            @RequestBody LandingConfig req) {
        return Result.ok(adminMgmtService.updateLanding(id, req));
    }

    // ---- 试听课管理 ----

    /**
     * 试听课列表（分页）
     * GET /api/admin/trial-lessons?page=1&size=20
     */
    @GetMapping("/trial-lessons")
    public Result<PageResult<TrialLessonResponse>> listTrialLessons(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(adminMgmtService.listTrialLessons(page, size));
    }

    /**
     * 新增试听课
     * POST /api/admin/trial-lessons
     */
    @PostMapping("/trial-lessons")
    public Result<TrialLessonResponse> addTrialLesson(@Valid @RequestBody SaveTrialLessonRequest req) {
        return Result.ok(adminMgmtService.addTrialLesson(req));
    }

    /**
     * 更新试听课
     * PUT /api/admin/trial-lessons/{id}
     */
    @PutMapping("/trial-lessons/{id}")
    public Result<TrialLessonResponse> updateTrialLesson(
            @PathVariable Long id,
            @Valid @RequestBody SaveTrialLessonRequest req) {
        return Result.ok(adminMgmtService.updateTrialLesson(id, req));
    }

    /**
     * 删除试听课
     * DELETE /api/admin/trial-lessons/{id}
     */
    @DeleteMapping("/trial-lessons/{id}")
    public Result<Void> deleteTrialLesson(@PathVariable Long id) {
        adminMgmtService.deleteTrialLesson(id);
        return Result.ok();
    }
}
