package com.aicourse.dto.request.admin;

import lombok.Data;

/**
 * 管理端更新线索跟进状态请求
 */
@Data
public class UpdateLeadFollowRequest {

    /**
     * 跟进状态
     * 0: 未跟进  1: 已联系  2: 已转化  3: 无意向
     */
    private Integer followStatus;

    /** 跟进备注 */
    private String followRemark;
}
