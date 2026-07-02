package com.aicourse.service;

import com.aicourse.dto.request.SaveTrialRecordRequest;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.TrialLessonResponse;
import com.aicourse.dto.response.TrialRecordResponse;

import java.util.List;

/**
 * 试听课程业务接口
 */
public interface TrialService {

    /**
     * 分页查询试听课程列表
     * 对齐前端：get('/api/trial-lessons', { page, size })
     * 返回格式：{ records:[], total:0, page:1, size:20 }
     *
     * @param page 页码（从1开始）
     * @param size 每页条数
     * @return 分页结果
     */
    PageResult<TrialLessonResponse> listTrialLessons(int page, int size);

    /**
     * 获取试听课程详情
     * 对齐前端：get('/api/trial-lessons/{id}')
     * 详情额外返回 videoUrl / externalLink
     *
     * @param id 课程 ID
     * @return 课程详情（含 videoUrl）
     */
    TrialLessonResponse getTrialLessonDetail(Long id);

    /**
     * 新增或更新试听记录
     * 对齐前端 detail.vue 三个场景：
     *   1. 预约试听  action=reserve   进入详情页时调用
     *   2. 开始/进度 action=watching  视频播放中，每15秒上报
     *   3. 完成      action=completed 视频播放结束
     *
     * @param userId  当前用户 ID（由 AuthInterceptor 注入）
     * @param request 上报数据
     * @return 最新试听记录
     */
    TrialRecordResponse saveTrialRecord(Long userId, SaveTrialRecordRequest request);

    /**
     * 查询我的试听记录列表（含课程基本信息）
     * 对齐前端"个人中心 - 我的试听"场景
     *
     * @param userId 当前用户 ID
     * @return 试听记录列表（按最近观看时间倒序）
     */
    List<TrialRecordResponse> getMyTrialRecords(Long userId);
}
