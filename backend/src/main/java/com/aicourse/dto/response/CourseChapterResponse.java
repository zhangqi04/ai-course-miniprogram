package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 课程大纲章节响应
 * 对齐前端 syllabus.vue 消费字段：
 *   chapter.id / chapter.chapterName / chapter.lessonCount / chapter.duration
 *   chapter.content / chapter.homeworkDesc
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseChapterResponse {

    private Long id;
    private String chapterName;
    private Integer lessonCount;
    /** 时长描述，如 "2小时30分" */
    private String duration;
    private Integer sortOrder;
    /**
     * 章节内容列表，每项含 title/summary
     * 如 [{"title":"什么是AI","summary":"了解AI基本概念"}]
     */
    private List<Map> content;
    /** 作业安排描述 */
    private String homeworkDesc;
}
