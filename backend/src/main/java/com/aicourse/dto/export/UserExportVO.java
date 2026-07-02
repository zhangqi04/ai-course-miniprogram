package com.aicourse.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户导出 Excel 数据对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserExportVO {

    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("昵称")
    private String nickname;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("微信号")
    private String wechatId;

    @ExcelProperty("来源渠道")
    private String channel;

    @ExcelProperty("注册时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
