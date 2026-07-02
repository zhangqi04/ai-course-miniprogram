package com.aicourse.mapper;

import com.aicourse.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper - 继承 BaseMapper，拥有完整 CRUD
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
