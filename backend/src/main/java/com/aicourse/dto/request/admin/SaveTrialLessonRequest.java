package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 新增/更新试听课请求
 */
@Data
public class SaveTrialLessonRequest {

    @NotBlank(message = "课程标题不能为空")
    private String title;

    private String summary;
    private String coverImage;
    private String videoUrl;

    /** 视频时长（秒） */
    private Integer duration;

    private Integer sortOrder;

    /** video / external */
    @NotBlank(message = "课程类型不能为空")
    private String lessonType;

    private String externalLink;

    /** 1=上架 0=下架 */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
