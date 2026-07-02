package com.aicourse.dto.request.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 新增/更新二维码请求
 */
@Data
public class SaveQrcodeRequest {

    @NotBlank(message = "名称不能为空")
    private String name;

    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;

    private String targetUrl;
    private String channel;
    private Integer sortOrder;

    /** 1=启用 0=停用 */
    private Integer isActive;
}
