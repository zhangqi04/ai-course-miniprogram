package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 线索响应 DTO（管理端用）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadContactResponse {

    private Long id;
    private Long userId;
    /** 用户昵称（关联查询） */
    private String nickname;
    private String phone;
    private String wechatId;
    private String learningGoal;
    private String remark;
    private String page;
    private String channel;
    /** 跟进状态 0:未跟进 1:已联系 2:已转化 3:无意向 */
    private Integer followStatus;
    private String followRemark;
    private LocalDateTime followedAt;
    private LocalDateTime createdAt;
}
