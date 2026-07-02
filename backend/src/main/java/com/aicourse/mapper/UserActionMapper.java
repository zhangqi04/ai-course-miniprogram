package com.aicourse.mapper;

import com.aicourse.entity.UserAction;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户行为埋点 Mapper
 */
@Mapper
public interface UserActionMapper extends BaseMapper<UserAction> {
}
