package com.aicourse.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 微信登录请求体
 * 对齐前端：post('/api/user/login', { code })
 */
@Data
public class LoginRequest {

    /**
     * 微信小程序 wx.login() 返回的临时 code
     */
    @NotBlank(message = "code 不能为空")
    private String code;
}
