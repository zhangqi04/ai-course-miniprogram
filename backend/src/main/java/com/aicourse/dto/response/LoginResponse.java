package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 * 对齐前端 store/user.js：
 *   setToken(res.token)
 *   setUser(res.userInfo)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /** JWT Token，前端存入 Storage 并在后续请求 Header 中携带 */
    private String token;

    /** 用户基本信息 */
    private UserInfoResponse userInfo;
}
