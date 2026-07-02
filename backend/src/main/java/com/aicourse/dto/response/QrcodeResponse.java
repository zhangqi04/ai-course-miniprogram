package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 二维码响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrcodeResponse {

    private Long id;
    private String name;
    private String imageUrl;
    private String targetUrl;
    private String channel;
    private Integer sortOrder;
}
