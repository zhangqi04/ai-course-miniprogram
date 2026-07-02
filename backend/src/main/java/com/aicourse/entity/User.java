package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体 - 对应 user 表
 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信 openid，唯一标识 */
    private String openid;

    /** 微信昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatarUrl;

    /** 手机号（用户在下单时填写，可为空） */
    private String phone;

    /** 微信号（用户在下单时填写，可为空） */
    private String wechatId;

    /** 注册渠道来源（从 query param 获取） */
    private String channel;

    /** 状态：1=正常，0=禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
