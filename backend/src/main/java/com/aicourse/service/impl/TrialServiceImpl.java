package com.aicourse.service.impl;

import com.aicourse.common.exception.BusinessException;
import com.aicourse.dto.request.SaveTrialRecordRequest;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.TrialLessonResponse;
import com.aicourse.dto.response.TrialRecordResponse;
import com.aicourse.entity.TrialLesson;
import com.aicourse.entity.TrialRecord;
import com.aicourse.mapper.TrialLessonMapper;
import com.aicourse.mapper.TrialRecordMapper;
import com.aicourse.service.TrialService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 试听课程业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrialServiceImpl implements TrialService {

    private final TrialLessonMapper trialLessonMapper;
    private final TrialRecordMapper trialRecordMapper;

    /** 合法的 action 枚举值 */
    private static final List<String> VALID_ACTIONS =
            Arrays.asList("reserve", "watching", "completed");

    // ================================================================
    // 1. 试听课程列表（分页）
    // ================================================================

    @Override
    public PageResult<TrialLessonResponse> listTrialLessons(int page, int size) {
        // 参数防御
        page = Math.max(1, page);
        size = Math.min(Math.max(1, size), 100);

        Page<TrialLesson> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<TrialLesson> wrapper = new LambdaQueryWrapper<TrialLesson>()
                .eq(TrialLesson::getStatus, 1)
                .orderByAsc(TrialLesson::getSortOrder)
                .orderByAsc(TrialLesson::getId);

        Page<TrialLesson> result = trialLessonMapper.selectPage(pageParam, wrapper);

        // 列表不返回 videoUrl / externalLink（减少流量，前端列表页不需要）
        List<TrialLessonResponse> records = result.getRecords()
                .stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());

        return PageResult.of(records, result.getTotal(), page, size);
    }

    // ================================================================
    // 2. 试听课程详情
    // ================================================================

    @Override
    public TrialLessonResponse getTrialLessonDetail(Long id) {
        TrialLesson lesson = trialLessonMapper.selectOne(
                new LambdaQueryWrapper<TrialLesson>()
                        .eq(TrialLesson::getId, id)
                        .eq(TrialLesson::getStatus, 1)
        );
        if (lesson == null) {
            throw new BusinessException(404, "试听课程不存在或已下架");
        }
        // 详情返回完整字段（包含 videoUrl / externalLink）
        return toDetailResponse(lesson);
    }

    // ================================================================
    // 3. 保存试听记录（预约 / 进度上报 / 完成）
    // ================================================================

    @Override
    public TrialRecordResponse saveTrialRecord(Long userId, SaveTrialRecordRequest request) {
        // 校验 action 枚举值
        if (!VALID_ACTIONS.contains(request.getAction())) {
            throw new BusinessException(400,
                    "action 参数非法，允许值：reserve / watching / completed");
        }

        // 校验课程是否存在（状态=1）
        TrialLesson lesson = trialLessonMapper.selectById(request.getLessonId());
        if (lesson == null || lesson.getStatus() != 1) {
            throw new BusinessException(404, "试听课程不存在或已下架");
        }

        // 查询该用户对该课程的已有记录（唯一约束 uk_user_lesson）
        TrialRecord existing = trialRecordMapper.selectOne(
                new LambdaQueryWrapper<TrialRecord>()
                        .eq(TrialRecord::getUserId, userId)
                        .eq(TrialRecord::getLessonId, request.getLessonId())
        );

        TrialRecord record;
        if (existing == null) {
            // ---- 首次：新建记录 ----
            record = new TrialRecord();
            record.setUserId(userId);
            record.setLessonId(request.getLessonId());
            record.setAction(request.getAction());
            record.setWatchDuration(request.getWatchDuration());
            record.setWatchPercentage(request.getWatchPercentage());
            record.setIsCompleted(
                    "completed".equals(request.getAction()) ? 1 : 0
            );
            record.setLastWatchAt(
                    "reserve".equals(request.getAction()) ? null : LocalDateTime.now()
            );
            trialRecordMapper.insert(record);
            log.info("[试听记录] 新增 userId={}, lessonId={}, action={}",
                    userId, request.getLessonId(), request.getAction());
        } else {
            // ---- 已有：更新记录 ----
            record = existing;

            // action 只能单向升级：reserve → watching → completed
            String newAction = upgradeAction(existing.getAction(), request.getAction());
            record.setAction(newAction);

            // watchDuration 取 max，防止乱序上报导致时长倒退
            if (request.getWatchDuration() > existing.getWatchDuration()) {
                record.setWatchDuration(request.getWatchDuration());
            }

            // watchPercentage 同样取 max
            if (request.getWatchPercentage() > existing.getWatchPercentage()) {
                record.setWatchPercentage(request.getWatchPercentage());
            }

            // 一旦 completed 就不再回退
            if ("completed".equals(request.getAction()) || existing.getIsCompleted() == 1) {
                record.setIsCompleted(1);
                record.setAction("completed");
            }

            // 非预约行为更新最后观看时间
            if (!"reserve".equals(request.getAction())) {
                record.setLastWatchAt(LocalDateTime.now());
            }

            trialRecordMapper.updateById(record);
            log.info("[试听记录] 更新 userId={}, lessonId={}, action={}, duration={}s",
                    userId, request.getLessonId(), record.getAction(), record.getWatchDuration());
        }

        return toRecordResponse(record, lesson);
    }

    // ================================================================
    // 4. 我的试听记录列表
    // ================================================================

    @Override
    public List<TrialRecordResponse> getMyTrialRecords(Long userId) {
        // 联表查询，带课程基础信息
        List<TrialRecord> records = trialRecordMapper.selectMyRecordsWithLesson(userId);
        return records.stream()
                .map(r -> toRecordResponseFromJoin(r))
                .collect(Collectors.toList());
    }

    // ================================================================
    // 私有转换方法
    // ================================================================

    /**
     * 列表响应：不含 videoUrl / externalLink
     */
    private TrialLessonResponse toListResponse(TrialLesson lesson) {
        return TrialLessonResponse.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .summary(lesson.getSummary())
                .coverImage(lesson.getCoverImage())
                .duration(lesson.getDuration())
                .sortOrder(lesson.getSortOrder())
                .lessonType(lesson.getLessonType())
                // 列表不暴露播放地址，防止未授权直接访问视频
                .videoUrl(null)
                .externalLink(null)
                .build();
    }

    /**
     * 详情响应：完整字段
     */
    private TrialLessonResponse toDetailResponse(TrialLesson lesson) {
        return TrialLessonResponse.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .summary(lesson.getSummary())
                .coverImage(lesson.getCoverImage())
                .videoUrl(lesson.getVideoUrl())
                .duration(lesson.getDuration())
                .sortOrder(lesson.getSortOrder())
                .lessonType(lesson.getLessonType())
                .externalLink(lesson.getExternalLink())
                .build();
    }

    /**
     * 保存/更新后的记录响应（直接使用 TrialLesson 对象）
     */
    private TrialRecordResponse toRecordResponse(TrialRecord record, TrialLesson lesson) {
        return TrialRecordResponse.builder()
                .id(record.getId())
                .lessonId(record.getLessonId())
                .lessonTitle(lesson.getTitle())
                .lessonCoverImage(lesson.getCoverImage())
                .lessonDuration(lesson.getDuration())
                .lessonType(lesson.getLessonType())
                .action(record.getAction())
                .watchDuration(record.getWatchDuration())
                .watchPercentage(record.getWatchPercentage())
                .isCompleted(record.getIsCompleted() == 1)
                .lastWatchAt(record.getLastWatchAt())
                .createdAt(record.getCreatedAt())
                .build();
    }

    /**
     * 联表查询结果转 DTO
     * TrialRecord 中通过 @TableField(exist=false) 承接了 JOIN 带出的 lesson 字段
     */
    private TrialRecordResponse toRecordResponseFromJoin(TrialRecord record) {
        return TrialRecordResponse.builder()
                .id(record.getId())
                .lessonId(record.getLessonId())
                .lessonTitle(record.getLessonTitle())
                .lessonCoverImage(record.getLessonCoverImage())
                .lessonDuration(record.getLessonDuration())
                .lessonType(record.getLessonType())
                .action(record.getAction())
                .watchDuration(record.getWatchDuration())
                .watchPercentage(record.getWatchPercentage())
                .isCompleted(record.getIsCompleted() == 1)
                .lastWatchAt(record.getLastWatchAt())
                .createdAt(record.getCreatedAt())
                .build();
    }

    /**
     * action 升级规则（单向）
     * reserve → watching → completed
     * 传入 "reserve" 不会降级 "watching" 状态
     */
    private String upgradeAction(String current, String incoming) {
        int currentLevel = actionLevel(current);
        int incomingLevel = actionLevel(incoming);
        return incomingLevel > currentLevel ? incoming : current;
    }

    private int actionLevel(String action) {
        switch (action) {
            case "reserve":   return 0;
            case "watching":  return 1;
            case "completed": return 2;
            default:          return 0;
        }
    }
}
