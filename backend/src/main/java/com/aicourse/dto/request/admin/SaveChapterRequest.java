package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 新增/更新课程章节请求
 */
@Data
public class SaveChapterRequest {

    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    @NotBlank(message = "章节名称不能为空")
    private String chapterName;

    /** 节数 */
    private Integer lessonCount;

    /** 时长描述，如"2小时30分" */
    private String duration;

    private Integer sortOrder;
}
