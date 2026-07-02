package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户行为埋点实体 - 对应 user_action 表
 */
@Data
@TableName("user_action")
public class UserAction {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户 ID（未登录时为 null） */
    private Long userId;

    /** 行为类型（view_home / click_buy / claim_coupon 等） */
    private String actionType;

    /** 行为关联值（如课程ID、优惠券ID） */
    private String actionValue;

    /** 触发页面路径 */
    private String page;

    /** 渠道标识 */
    private String channel;

    /**
     * 扩展数据（JSON 字符串，如 watchDuration / lessonTitle）
     * 前端传入 extraData 对象，这里存为 JSON 字符串
     */
    private String extraData;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
