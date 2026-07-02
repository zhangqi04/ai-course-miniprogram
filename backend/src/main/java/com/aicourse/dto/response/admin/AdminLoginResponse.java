package com.aicourse.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员登录响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginResponse {

    /** 管理端 JWT Token */
    private String token;

    /** 管理员信息 */
    private AdminInfoVO adminInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminInfoVO {
        private Long id;
        private String username;
        private String nickname;
        private String role;
    }
}
