package com.aicourse.service;

import com.aicourse.dto.response.CourseChapterResponse;
import com.aicourse.dto.response.CourseConfigResponse;
import com.aicourse.dto.response.QrcodeResponse;
import com.aicourse.dto.response.ReviewResponse;
import com.aicourse.entity.CourseConfig;

import java.util.List;

/**
 * 课程业务接口（含 review / qrcode，对齐 order.js 全部辅助接口）
 */
public interface CourseService {

    /**
     * 获取当前生效的课程配置
     * 对齐前端：get('/api/course/config')
     * 返回字段：courseName / courseDesc / price / originalPrice / targetUrl
     */
    CourseConfigResponse getCourseConfig();

    /**
     * 获取课程大纲章节列表（按 sortOrder 升序）
     * 对齐前端：get('/api/course/syllabus')
     */
    List<CourseChapterResponse> getSyllabus();

    /**
     * 获取展示中的学员评价列表
     * 对齐前端：get('/api/reviews')
     */
    List<ReviewResponse> getReviews();

    /**
     * 获取启用中的二维码列表
     * 对齐前端：get('/api/qrcodes')
     */
    List<QrcodeResponse> getQRCodes();

    /**
     * 获取当前生效课程配置原始实体（供 OrderService 内部调用）
     */
    CourseConfig getActiveCourseConfig();
}
