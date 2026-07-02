package com.aicourse.dto.request;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 保存试听记录请求
 * 对接前端 detail.vue 的观看进度上报逻辑：
 *   - 预约试听（action=reserve）：进入试听详情页时创建记录
 *   - 开始/进度上报（action=watching）：视频播放/每15秒上报
 *   - 结束/完成（action=completed）：视频播放完毕
 */
@Data
public class SaveTrialRecordRequest {

    /** 试听课程 ID */
    @NotNull(message = "lessonId 不能为空")
    private Long lessonId;

    /**
     * 行为类型：
     * reserve   - 预约试听（进入详情页）
     * watching  - 观看中（进度上报）
     * completed - 已完成
     */
    @NotNull(message = "action 不能为空")
    private String action;

    /**
     * 本次上报的累计观看时长（秒）
     * 后端取 max(已有, 上报值)，防止乱序上报导致时长倒退
     */
    @Min(value = 0, message = "watchDuration 不能为负数")
    private Integer watchDuration = 0;

    /**
     * 观看进度百分比（0-100）
     */
    @Min(0) @Max(100)
    private Integer watchPercentage = 0;
}
