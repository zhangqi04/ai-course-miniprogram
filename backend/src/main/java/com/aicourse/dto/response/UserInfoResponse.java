package com.aicourse.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户信息响应
 * 对齐前端 store/user.js：
 *   userInfo.value?.nickname
 *   userInfo.value?.avatarUrl
 *   userInfo.value?.id
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {

    private Long id;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatarUrl;

    /** 手机号（脱敏可在 Service 层处理） */
    private String phone;

    /** 微信号 */
    private String wechatId;

    /** 注册渠道 */
    private String channel;

    /** 注册时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
