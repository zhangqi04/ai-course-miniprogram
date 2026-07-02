package com.aicourse.controller;

import com.aicourse.dto.response.*;
import com.aicourse.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 课程辅助接口（对齐 order.js 中除下单外的其余接口）
 * <p>
 *   GET /api/course/config   - 课程定价配置（buy/index.vue + index.vue 使用）
 *   GET /api/course/syllabus - 课程大纲章节（index.vue 使用）
 *   GET /api/reviews         - 学员评价列表（index.vue 使用）
 *   GET /api/qrcodes         - 二维码列表（order.js getQRCodes）
 */
@RestController
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    /**
     * 获取课程配置（定价信息）
     * <p>
     * 对齐前端：get('/api/course/config')
     * 消费字段：courseName / courseDesc / price / originalPrice / targetUrl
     * 用途：buy/index.vue 展示课程价格 + 计算折后价；index.vue Hero 区价格展示
     */
    @GetMapping("/api/course/config")
    public Result<CourseConfigResponse> getCourseConfig() {
        return Result.ok(courseService.getCourseConfig());
    }

    /**
     * 获取课程大纲
     * <p>
     * 对齐前端：get('/api/course/syllabus')
     * 消费字段：chapter.id / chapter.chapterName / chapter.lessonCount / chapter.duration
     * 用途：index.vue 大纲预览（取前3章）+ 完整大纲页
     */
    @GetMapping("/api/course/syllabus")
    public Result<List<CourseChapterResponse>> getSyllabus() {
        return Result.ok(courseService.getSyllabus());
    }

    /**
     * 获取学员评价
     * <p>
     * 对齐前端：get('/api/reviews')
     * 消费字段：id / studentName / avatar / rating / content / tags
     * 用途：index.vue 横向滚动评价区
     */
    @GetMapping("/api/reviews")
    public Result<List<ReviewResponse>> getReviews() {
        return Result.ok(courseService.getReviews());
    }

    /**
     * 获取二维码列表
     * <p>
     * 对齐前端：get('/api/qrcodes')
     */
    @GetMapping("/api/qrcodes")
    public Result<List<QrcodeResponse>> getQRCodes() {
        return Result.ok(courseService.getQRCodes());
    }
}
