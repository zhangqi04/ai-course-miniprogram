package com.aicourse.dto.request;

import lombok.Data;

/**
 * 用户提交联系方式（留资）请求
 */
@Data
public class SubmitContactRequest {

    /** 手机号 */
    private String phone;

    /** 微信号 */
    private String wechatId;

    /**
     * 学习目标
     * 可选值：转行求职 / 工作提效 / 兴趣探索 / 备考证书 / 其他
     */
    private String learningGoal;

    /** 用户留言/备注 */
    private String remark;

    /** 留资页面路径 */
    private String page;

    /** 来源渠道（由前端 request.js 自动附加） */
    private String channel;
}
