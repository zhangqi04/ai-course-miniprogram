package com.aicourse.mapper;

import com.aicourse.entity.Review;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学员评价 Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
