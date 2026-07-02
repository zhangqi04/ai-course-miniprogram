package com.aicourse.service;

import com.aicourse.dto.export.OrderExportVO;
import com.aicourse.dto.export.UserExportVO;
import com.aicourse.dto.request.admin.*;
import com.aicourse.dto.response.*;
import com.aicourse.dto.response.admin.DashboardResponse;
import com.aicourse.entity.*;

import java.util.List;

/**
 * 管理端业务服务（CRUD 汇总接口）
 */
public interface AdminMgmtService {

    // ---- 数据概览 ----
    DashboardResponse getDashboard();

    // ---- 用户管理 ----
    PageResult<UserInfoResponse> listUsers(int page, int size, String keyword, String channel);
    void updateUserStatus(Long userId, int status);

    // ---- 线索管理（基于 lead_contact 表）----
    PageResult<LeadContactResponse> listLeads(int page, int size, String channel, Integer followStatus);
    void updateLeadFollow(Long id, Integer followStatus, String followRemark);

    // ---- 课程配置 ----
    CourseConfigResponse getCourseConfig();
    CourseConfigResponse updateCourseConfig(Long id, com.aicourse.entity.CourseConfig req);

    // ---- 课程大纲章节 ----
    List<CourseChapterResponse> listChapters(Long courseId);
    CourseChapterResponse addChapter(SaveChapterRequest req);
    CourseChapterResponse updateChapter(Long id, SaveChapterRequest req);
    void deleteChapter(Long id);

    // ---- 落地页配置 ----
    com.aicourse.dto.response.LandingResponse getLanding();
    com.aicourse.dto.response.LandingResponse updateLanding(Long id, com.aicourse.entity.LandingConfig req);

    // ---- 试听课管理 ----
    PageResult<TrialLessonResponse> listTrialLessons(int page, int size);
    TrialLessonResponse addTrialLesson(SaveTrialLessonRequest req);
    TrialLessonResponse updateTrialLesson(Long id, SaveTrialLessonRequest req);
    void deleteTrialLesson(Long id);

    // ---- 优惠券管理 ----
    PageResult<CouponResponse> listCoupons(int page, int size);
    CouponResponse addCoupon(SaveCouponRequest req);
    CouponResponse updateCoupon(Long id, SaveCouponRequest req);
    void disableCoupon(Long id);

    /** 重置优惠券领取记录（清空 user_coupon 表并重置 claimed_count） */
    void resetCouponClaims();

    // ---- 订单管理 ----
    PageResult<OrderDetailResponse> listOrders(int page, int size, String channel);

    // ---- 评价管理 ----
    List<ReviewResponse> listReviews();
    ReviewResponse addReview(SaveReviewRequest req);
    ReviewResponse updateReview(Long id, SaveReviewRequest req);
    void deleteReview(Long id);

    // ---- 二维码管理 ----
    List<QrcodeResponse> listQrcodes();
    QrcodeResponse addQrcode(SaveQrcodeRequest req);
    QrcodeResponse updateQrcode(Long id, SaveQrcodeRequest req);
    void deleteQrcode(Long id);

    // ---- 导出 Excel ----
    List<UserExportVO> exportUsers(String keyword, String channel);
    List<UserExportVO> exportLeads(String channel, Integer followStatus);
    List<OrderExportVO> exportOrders(String channel);

    // ---- 行为埋点查询 ----
    PageResult<com.aicourse.entity.UserAction> listActions(int page, int size, String actionType, String channel);
}

