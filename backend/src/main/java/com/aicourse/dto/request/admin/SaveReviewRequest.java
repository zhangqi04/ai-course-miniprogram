package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 新增/更新学员评价请求
 */
@Data
public class SaveReviewRequest {

    @NotBlank(message = "学员昵称不能为空")
    private String studentName;

    private String avatar;

    /** 评分 1-5 */
    @NotNull(message = "评分不能为空")
    private Integer rating;

    @NotBlank(message = "评价内容不能为空")
    private String content;

    /** JSON 数组字符串，如 ["内容丰富","讲师专业"] */
    private String tags;

    /** 项目成果图片URL列表（JSON数组） */
    private String projectImageUrls;

    /** 就业信息：公司/职位 */
    private String employmentInfo;

    /** 作品案例图片URL列表（JSON数组） */
    private String workCaseUrls;

    /** 1=展示 0=隐藏 */
    private Integer isShow;

    private Integer sortOrder;
}
