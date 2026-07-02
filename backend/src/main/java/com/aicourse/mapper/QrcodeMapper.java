package com.aicourse.mapper;

import com.aicourse.entity.Qrcode;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 二维码 Mapper
 */
@Mapper
public interface QrcodeMapper extends BaseMapper<Qrcode> {
}
