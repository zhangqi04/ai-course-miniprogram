package com.aicourse.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 管理后台数据概览响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    // ---- 用户统计 ----
    /** 累计注册用户数 */
    private Long totalUsers;
    /** 今日新增用户数 */
    private Long todayNewUsers;

    // ---- 订单统计 ----
    /** 累计创建订单数 */
    private Long totalOrders;
    /** 今日创建订单数 */
    private Long todayOrders;

    // ---- 优惠券统计 ----
    /** 累计领取优惠券次数 */
    private Long totalCouponClaims;

    // ---- 试听统计 ----
    /** 累计试听记录数（UV去重前） */
    private Long totalTrialRecords;

    // ---- 线索统计 ----
    /** 累计留资线索数（phone 不为空的用户） */
    private Long totalLeads;

    /** 访问量（view_home 事件总数） */
    private Long totalPageViews;

    /** 线索转化率（orders / leads × 100，百分比） */
    private Double leadsConversionRate;

    // ---- 渠道统计 ----
    /** 各渠道用户数分布 */
    private List<ChannelStat> channelStats;

    // ---- 近7日趋势 ----
    /** 近7日每日访问量（view_home 事件数） */
    private List<TrendPoint> uvTrend;

    /** 近7日每日报名点击量（click_signup 事件数） */
    private List<TrendPoint> signupTrend;

    // ---- 各渠道转化数据 ----
    /** 各渠道的访问、留资、订单和转化率 */
    private List<ChannelConversion> channelConversions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChannelStat {
        private String channel;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        /** 日期 MM-dd */
        private String date;
        /** 数量 */
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChannelConversion {
        /** 渠道编码 */
        private String channel;
        /** 渠道名称（中文） */
        private String channelName;
        /** 访问量（view_home 事件） */
        private long pageViews;
        /** 留资数（submit_contact 事件） */
        private long leads;
        /** 订单数 */
        private long orders;
        /** 转化率（%） */
        private double conversionRate;
    }
}
