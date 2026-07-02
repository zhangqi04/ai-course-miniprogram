package com.aicourse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户留资线索表（需求说明书第十条数据库设计 lead_contact）
 */
@Data
@TableName("lead_contact")
public class LeadContact {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（未登录时为NULL） */
    private Long userId;

    /** 手机号 */
    private String phone;

    /** 微信号 */
    private String wechatId;

    /** 学习目标（如：转行/提效/考证） */
    private String learningGoal;

    /** 用户备注/留言 */
    private String remark;

    /** 留资页面路径 */
    private String page;

    /** 来源渠道 */
    private String channel;

    /**
     * 跟进状态
     * 0: 未跟进
     * 1: 已联系
     * 2: 已转化
     * 3: 无意向
     */
    private Integer followStatus;

    /** 跟进备注（运营填写） */
    private String followRemark;

    /** 最后跟进时间 */
    private LocalDateTime followedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
