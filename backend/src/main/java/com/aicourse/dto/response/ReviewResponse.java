package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 学员评价响应
 * 对齐前端 review 消费字段：
 *   item.id / item.studentName / item.avatar / item.rating / item.content / item.tags
 *   item.projectImageUrls / item.employmentInfo / item.workCaseUrls
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    private Long id;
    private String studentName;
    private String avatar;
    /** 评分 1-5 */
    private Integer rating;
    private String content;
    /**
     * 标签列表（前端 v-for="tag in item.tags"）
     * 数据库存 JSON 字符串，此处反序列化为 List 返回
     */
    private List<String> tags;

    /** 项目成果图片URL列表 */
    private List<String> projectImageUrls;

    /** 就业信息：公司/职位 */
    private String employmentInfo;

    /** 作品案例图片URL列表 */
    private List<String> workCaseUrls;
}
