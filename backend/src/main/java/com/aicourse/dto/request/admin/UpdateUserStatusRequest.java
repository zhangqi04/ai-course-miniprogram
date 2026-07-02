package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 更新用户状态请求
 */
@Data
public class UpdateUserStatusRequest {

    /** 1=正常 0=禁用 */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
