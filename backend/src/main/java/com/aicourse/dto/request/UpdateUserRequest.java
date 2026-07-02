package com.aicourse.dto.request;

import lombok.Data;

/**
 * 更新用户信息请求体
 * 对齐前端：put('/api/user/info', data)
 * 所有字段均为可选，仅传入的字段会被更新
 */
@Data
public class UpdateUserRequest {

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatarUrl;

    /** 手机号 */
    private String phone;

    /** 微信号 */
    private String wechatId;

    /** 来源渠道 */
    private String channel;
}
