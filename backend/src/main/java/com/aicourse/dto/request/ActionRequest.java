package com.aicourse.dto.request;

import lombok.Data;

/**
 * 用户行为上报请求 DTO
 * <p>
 * 对齐前端 api/action.js track() 函数发送的字段：
 *   actionType / actionValue / page / channel / extraData
 */
@Data
public class ActionRequest {

    /**
     * 行为类型（必填）
     * 枚举值：view_home / click_signup / click_trial / click_buy
     *         claim_coupon / submit_contact / click_wechat / click_group / claim_material
     */
    private String actionType;

    /** 行为关联值，如课程ID "1"、优惠券ID "10"（可为空字符串） */
    private String actionValue;

    /** 触发页面路径，如 "/pages/index/index" */
    private String page;

    /** 渠道标识，由前端 request.js 自动附加 */
    private String channel;

    /**
     * 扩展数据（JSON 对象，前端传入 extra 字段）
     * 示例：{ "watchDuration": 60, "lessonTitle": "AI入门" }
     */
    private Object extraData;
}
