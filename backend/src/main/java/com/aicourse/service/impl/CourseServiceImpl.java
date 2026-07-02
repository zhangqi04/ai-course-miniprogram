package com.aicourse.service.impl;

import cn.hutool.json.JSONUtil;
import com.aicourse.common.exception.BusinessException;
import com.aicourse.dto.response.CourseChapterResponse;
import com.aicourse.dto.response.CourseConfigResponse;
import com.aicourse.dto.response.QrcodeResponse;
import com.aicourse.dto.response.ReviewResponse;
import com.aicourse.entity.CourseChapter;
import com.aicourse.entity.CourseConfig;
import com.aicourse.entity.Qrcode;
import com.aicourse.entity.Review;
import com.aicourse.mapper.CourseChapterMapper;
import com.aicourse.mapper.CourseConfigMapper;
import com.aicourse.mapper.QrcodeMapper;
import com.aicourse.mapper.ReviewMapper;
import com.aicourse.service.CourseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseConfigMapper  courseConfigMapper;
    private final CourseChapterMapper courseChapterMapper;
    private final ReviewMapper        reviewMapper;
    private final QrcodeMapper        qrcodeMapper;

    // ================================================================
    // 1. 课程配置
    // ================================================================

    @Override
    public CourseConfigResponse getCourseConfig() {
        CourseConfig config = getActiveCourseConfig();
        if (config == null) {
            throw new BusinessException(404, "课程配置未找到");
        }
        return toCourseConfigResponse(config);
    }

    @Override
    public CourseConfig getActiveCourseConfig() {
        return courseConfigMapper.selectOne(
                new LambdaQueryWrapper<CourseConfig>()
                        .eq(CourseConfig::getIsActive, 1)
                        .orderByDesc(CourseConfig::getId)
                        .last("LIMIT 1")
        );
    }

    // ================================================================
    // 2. 课程大纲
    // ================================================================

    @Override
    public List<CourseChapterResponse> getSyllabus() {
        CourseConfig config = getActiveCourseConfig();
        if (config == null) {
            return Collections.emptyList();
        }
        List<CourseChapter> chapters = courseChapterMapper.selectList(
                new LambdaQueryWrapper<CourseChapter>()
                        .eq(CourseChapter::getCourseId, config.getId())
                        .orderByAsc(CourseChapter::getSortOrder)
        );
        return chapters.stream()
                .map(this::toChapterResponse)
                .collect(Collectors.toList());
    }

    // ================================================================
    // 3. 学员评价
    // ================================================================

    @Override
    public List<ReviewResponse> getReviews() {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getIsShow, 1)
                        .orderByAsc(Review::getSortOrder)
                        .orderByDesc(Review::getId)
        );
        return reviews.stream()
                .map(this::toReviewResponse)
                .collect(Collectors.toList());
    }

    // ================================================================
    // 4. 二维码
    // ================================================================

    @Override
    public List<QrcodeResponse> getQRCodes() {
        List<Qrcode> qrcodes = qrcodeMapper.selectList(
                new LambdaQueryWrapper<Qrcode>()
                        .eq(Qrcode::getIsActive, 1)
                        .orderByAsc(Qrcode::getSortOrder)
        );
        return qrcodes.stream()
                .map(this::toQrcodeResponse)
                .collect(Collectors.toList());
    }

    // ================================================================
    // 私有转换方法
    // ================================================================

    private CourseConfigResponse toCourseConfigResponse(CourseConfig config) {
        return CourseConfigResponse.builder()
                .id(config.getId())
                .courseName(config.getCourseName())
                .courseDesc(config.getCourseDesc())
                .price(config.getPrice())
                .originalPrice(config.getOriginalPrice())
                .targetUrl(config.getTargetUrl())
                .build();
    }

    private CourseChapterResponse toChapterResponse(CourseChapter chapter) {
        List<Map> content = null;
        if (StringUtils.hasText(chapter.getContent())) {
            try {
                content = JSONUtil.toList(chapter.getContent(), Map.class);
            } catch (Exception e) {
                log.warn("[章节内容解析失败] chapterId={}, content={}", chapter.getId(), chapter.getContent());
            }
        }
        return CourseChapterResponse.builder()
                .id(chapter.getId())
                .chapterName(chapter.getChapterName())
                .lessonCount(chapter.getLessonCount())
                .duration(chapter.getDuration())
                .sortOrder(chapter.getSortOrder())
                .content(content)
                .homeworkDesc(chapter.getHomeworkDesc())
                .build();
    }

    private ReviewResponse toReviewResponse(Review review) {
        // 将数据库中存储的 JSON 字符串反序列化为 List<String>
        List<String> tags = null;
        if (StringUtils.hasText(review.getTags())) {
            try {
                tags = JSONUtil.toList(review.getTags(), String.class);
            } catch (Exception e) {
                log.warn("[评价标签解析失败] reviewId={}, tags={}", review.getId(), review.getTags());
            }
        }
        List<String> projectImageUrls = null;
        if (StringUtils.hasText(review.getProjectImageUrls())) {
            try {
                projectImageUrls = JSONUtil.toList(review.getProjectImageUrls(), String.class);
            } catch (Exception ignored) {}
        }
        List<String> workCaseUrls = null;
        if (StringUtils.hasText(review.getWorkCaseUrls())) {
            try {
                workCaseUrls = JSONUtil.toList(review.getWorkCaseUrls(), String.class);
            } catch (Exception ignored) {}
        }
        return ReviewResponse.builder()
                .id(review.getId())
                .studentName(review.getStudentName())
                .avatar(review.getAvatar())
                .rating(review.getRating())
                .content(review.getContent())
                .tags(tags)
                .projectImageUrls(projectImageUrls)
                .employmentInfo(review.getEmploymentInfo())
                .workCaseUrls(workCaseUrls)
                .build();
    }

    private QrcodeResponse toQrcodeResponse(Qrcode qrcode) {
        return QrcodeResponse.builder()
                .id(qrcode.getId())
                .name(qrcode.getName())
                .imageUrl(qrcode.getImageUrl())
                .targetUrl(qrcode.getTargetUrl())
                .channel(qrcode.getChannel())
                .sortOrder(qrcode.getSortOrder())
                .build();
    }
}
