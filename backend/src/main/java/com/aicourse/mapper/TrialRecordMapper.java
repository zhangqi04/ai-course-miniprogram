package com.aicourse.mapper;

import com.aicourse.entity.TrialRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 试听记录 Mapper
 */
@Mapper
public interface TrialRecordMapper extends BaseMapper<TrialRecord> {

    /**
     * 查询用户的试听记录列表（联表查询课程标题/封面）
     * 用于 GET /api/trial-records/my
     */
    @Select("SELECT tr.*, tl.title AS lessonTitle, tl.cover_image AS lessonCoverImage, " +
            "       tl.duration AS lessonDuration, tl.lesson_type AS lessonType " +
            "FROM trial_record tr " +
            "LEFT JOIN trial_lesson tl ON tr.lesson_id = tl.id " +
            "WHERE tr.user_id = #{userId} " +
            "ORDER BY tr.updated_at DESC")
    List<TrialRecord> selectMyRecordsWithLesson(@Param("userId") Long userId);
}
