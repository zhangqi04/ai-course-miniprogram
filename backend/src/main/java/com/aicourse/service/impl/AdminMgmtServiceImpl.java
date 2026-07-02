package com.aicourse.service.impl;

import cn.hutool.json.JSONUtil;
import com.aicourse.common.exception.BusinessException;
import com.aicourse.dto.export.OrderExportVO;
import com.aicourse.dto.export.UserExportVO;
import com.aicourse.dto.request.admin.*;
import com.aicourse.dto.response.*;
import com.aicourse.dto.response.admin.DashboardResponse;
import com.aicourse.entity.*;
import com.aicourse.mapper.*;
import com.aicourse.service.AdminMgmtService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理端 CRUD 业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMgmtServiceImpl implements AdminMgmtService {

    private final UserMapper            userMapper;
    private final CourseConfigMapper    courseConfigMapper;
    private final CourseChapterMapper   courseChapterMapper;
    private final LandingConfigMapper   landingConfigMapper;
    private final TrialLessonMapper     trialLessonMapper;
    private final TrialRecordMapper     trialRecordMapper;
    private final CouponMapper          couponMapper;
    private final UserCouponMapper      userCouponMapper;
    private final OrderMapper           orderMapper;
    private final ReviewMapper          reviewMapper;
    private final QrcodeMapper          qrcodeMapper;
    private final UserActionMapper      userActionMapper;
    private final LeadContactMapper     leadContactMapper;
    private final SourceChannelMapper    sourceChannelMapper;

    // ================================================================
    // 数据概览
    // ================================================================

    @Override
    public DashboardResponse getDashboard() {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);

        long totalUsers    = userMapper.selectCount(null);
        long todayNewUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreatedAt, todayStart));
        long totalOrders   = orderMapper.selectCount(null);
        long todayOrders   = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, todayStart));
        long totalClaims   = userCouponMapper.selectCount(null);
        long totalTrials   = trialRecordMapper.selectCount(null);

        // 线索数：来自 lead_contact 表（需求说明书要求的独立线索表）
        long totalLeads = leadContactMapper.selectCount(null);

        // 访问量：view_home 事件总数
        long totalPageViews = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                .eq(UserAction::getActionType, "view_home"));

        // 线索转化率（%，保留两位小数）
        double leadsConversionRate = 0.0;
        if (totalLeads > 0) {
            leadsConversionRate = BigDecimal.valueOf((double) totalOrders / totalLeads * 100)
                    .setScale(2, RoundingMode.HALF_UP).doubleValue();
        }

        // 各渠道用户数
        List<DashboardResponse.ChannelStat> channelStats = userMapper.selectList(
                new LambdaQueryWrapper<User>().select(User::getChannel))
                .stream()
                .collect(Collectors.groupingBy(
                        u -> StringUtils.hasText(u.getChannel()) ? u.getChannel() : "direct",
                        Collectors.counting()))
                .entrySet().stream()
                .map(e -> DashboardResponse.ChannelStat.builder()
                        .channel(e.getKey()).count(e.getValue()).build())
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());

        // 近7日趋势：每天的 view_home 和 click_signup 数量
        List<DashboardResponse.TrendPoint> uvTrend = new java.util.ArrayList<>();
        List<DashboardResponse.TrendPoint> signupTrend = new java.util.ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = day.atStartOfDay();
            LocalDateTime dayEnd = day.atTime(23, 59, 59);
            String label = String.format("%02d-%02d", day.getMonthValue(), day.getDayOfMonth());

            long uvCount = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getActionType, "view_home")
                    .between(UserAction::getCreatedAt, dayStart, dayEnd));
            long signupCount = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getActionType, "click_signup")
                    .between(UserAction::getCreatedAt, dayStart, dayEnd));

            uvTrend.add(DashboardResponse.TrendPoint.builder().date(label).count(uvCount).build());
            signupTrend.add(DashboardResponse.TrendPoint.builder().date(label).count(signupCount).build());
        }

        // ---- 各渠道转化数据 ----
        Map<String, String> channelNameMap = new java.util.HashMap<>();
        channelNameMap.put("direct", "直接访问");
        sourceChannelMapper.selectList(null).forEach(sc -> channelNameMap.put(sc.getCode(), sc.getName()));

        List<DashboardResponse.ChannelConversion> channelConversions = new java.util.ArrayList<>();
        // 获取所有有行为记录的渠道
        List<String> channelsWithData = userActionMapper.selectList(
                new LambdaQueryWrapper<UserAction>()
                        .select(UserAction::getChannel)
                        .isNotNull(UserAction::getChannel)
                        .ne(UserAction::getChannel, "")
                        .groupBy(UserAction::getChannel))
                .stream().map(UserAction::getChannel).collect(Collectors.toList());
        // 加上"直接访问"
        if (!channelsWithData.contains("direct")) channelsWithData.add("direct");

        for (String ch : channelsWithData) {
            long pv = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getActionType, "view_home")
                    .eq(UserAction::getChannel, ch));
            long leads = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getActionType, "submit_contact")
                    .eq(UserAction::getChannel, ch));
            long orders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getChannel, ch));

            double rate = 0.0;
            if (pv > 0) {
                rate = BigDecimal.valueOf((double) orders / pv * 100)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue();
            }

            String displayName = channelNameMap.getOrDefault(ch, ch);
            channelConversions.add(DashboardResponse.ChannelConversion.builder()
                    .channel(ch)
                    .channelName(displayName)
                    .pageViews(pv)
                    .leads(leads)
                    .orders(orders)
                    .conversionRate(rate)
                    .build());
        }
        channelConversions.sort((a, b) -> Long.compare(b.getPageViews(), a.getPageViews()));

        return DashboardResponse.builder()
                .totalUsers(totalUsers)
                .todayNewUsers(todayNewUsers)
                .totalOrders(totalOrders)
                .todayOrders(todayOrders)
                .totalCouponClaims(totalClaims)
                .totalTrialRecords(totalTrials)
                .totalLeads(totalLeads)
                .totalPageViews(totalPageViews)
                .leadsConversionRate(leadsConversionRate)
                .channelStats(channelStats)
                .uvTrend(uvTrend)
                .signupTrend(signupTrend)
                .channelConversions(channelConversions)
                .build();
    }

    // ================================================================
    // 用户管理
    // ================================================================

    @Override
    public PageResult<UserInfoResponse> listUsers(int page, int size, String keyword, String channel) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getOpenid, keyword));
        }
        if (StringUtils.hasText(channel)) {
            wrapper.eq(User::getChannel, channel);
        }
        IPage<User> iPage = userMapper.selectPage(new Page<>(page, size), wrapper);
        List<UserInfoResponse> records = iPage.getRecords().stream()
                .map(this::toUserInfoResponse).collect(Collectors.toList());
        return new PageResult<>(records, iPage.getTotal(), page, size);
    }

    @Override
    public void updateUserStatus(Long userId, int status) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("[Admin] 用户状态更新 userId={}, status={}", userId, status);
    }

    // ================================================================
    // 线索管理（基于 lead_contact 表）
    // ================================================================

    @Override
    public PageResult<LeadContactResponse> listLeads(int page, int size, String channel, Integer followStatus) {
        LambdaQueryWrapper<LeadContact> wrapper = new LambdaQueryWrapper<LeadContact>()
                .orderByDesc(LeadContact::getCreatedAt);
        if (StringUtils.hasText(channel)) {
            wrapper.eq(LeadContact::getChannel, channel);
        }
        if (followStatus != null) {
            wrapper.eq(LeadContact::getFollowStatus, followStatus);
        }
        IPage<LeadContact> iPage = leadContactMapper.selectPage(new Page<>(page, size), wrapper);
        List<LeadContactResponse> records = iPage.getRecords().stream()
                .map(this::toLeadContactResponse).collect(Collectors.toList());
        return new PageResult<>(records, iPage.getTotal(), page, size);
    }

    @Override
    public void updateLeadFollow(Long id, Integer followStatus, String followRemark) {
        LeadContact lead = leadContactMapper.selectById(id);
        if (lead == null) throw new BusinessException(404, "线索不存在");
        lead.setFollowStatus(followStatus);
        lead.setFollowRemark(followRemark);
        lead.setFollowedAt(LocalDateTime.now());
        leadContactMapper.updateById(lead);
    }

    private LeadContactResponse toLeadContactResponse(LeadContact lead) {
        // 关联查询用户昵称
        String nickname = null;
        if (lead.getUserId() != null) {
            User user = userMapper.selectById(lead.getUserId());
            if (user != null) nickname = user.getNickname();
        }
        return LeadContactResponse.builder()
                .id(lead.getId())
                .userId(lead.getUserId())
                .nickname(nickname)
                .phone(lead.getPhone())
                .wechatId(lead.getWechatId())
                .learningGoal(lead.getLearningGoal())
                .remark(lead.getRemark())
                .page(lead.getPage())
                .channel(lead.getChannel())
                .followStatus(lead.getFollowStatus())
                .followRemark(lead.getFollowRemark())
                .followedAt(lead.getFollowedAt())
                .createdAt(lead.getCreatedAt())
                .build();
    }

    // ================================================================
    // 课程配置
    // ================================================================

    @Override
    public CourseConfigResponse getCourseConfig() {
        CourseConfig config = activeConfig();
        if (config == null) throw new BusinessException(404, "课程配置未找到");
        return toCourseConfigResponse(config);
    }

    @Override
    public CourseConfigResponse updateCourseConfig(Long id, CourseConfig req) {
        CourseConfig config = courseConfigMapper.selectById(id);
        if (config == null) throw new BusinessException(404, "课程配置未找到");
        if (StringUtils.hasText(req.getCourseName())) config.setCourseName(req.getCourseName());
        if (StringUtils.hasText(req.getCourseDesc())) config.setCourseDesc(req.getCourseDesc());
        if (req.getPrice() != null) config.setPrice(req.getPrice());
        if (req.getOriginalPrice() != null) config.setOriginalPrice(req.getOriginalPrice());
        if (StringUtils.hasText(req.getTargetUrl())) config.setTargetUrl(req.getTargetUrl());
        if (req.getIsActive() != null) config.setIsActive(req.getIsActive());
        courseConfigMapper.updateById(config);
        return toCourseConfigResponse(config);
    }

    // ================================================================
    // 课程大纲章节
    // ================================================================

    @Override
    public List<CourseChapterResponse> listChapters(Long courseId) {
        LambdaQueryWrapper<CourseChapter> wrapper = new LambdaQueryWrapper<CourseChapter>()
                .orderByAsc(CourseChapter::getSortOrder);
        if (courseId != null) wrapper.eq(CourseChapter::getCourseId, courseId);
        return courseChapterMapper.selectList(wrapper).stream()
                .map(this::toChapterResponse).collect(Collectors.toList());
    }

    @Override
    public CourseChapterResponse addChapter(SaveChapterRequest req) {
        CourseChapter chapter = new CourseChapter();
        chapter.setCourseId(req.getCourseId());
        chapter.setChapterName(req.getChapterName());
        chapter.setLessonCount(req.getLessonCount() != null ? req.getLessonCount() : 0);
        chapter.setDuration(req.getDuration());
        chapter.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        courseChapterMapper.insert(chapter);
        return toChapterResponse(chapter);
    }

    @Override
    public CourseChapterResponse updateChapter(Long id, SaveChapterRequest req) {
        CourseChapter chapter = courseChapterMapper.selectById(id);
        if (chapter == null) throw new BusinessException(404, "章节不存在");
        if (StringUtils.hasText(req.getChapterName())) chapter.setChapterName(req.getChapterName());
        if (req.getLessonCount() != null) chapter.setLessonCount(req.getLessonCount());
        if (req.getDuration() != null) chapter.setDuration(req.getDuration());
        if (req.getSortOrder() != null) chapter.setSortOrder(req.getSortOrder());
        courseChapterMapper.updateById(chapter);
        return toChapterResponse(chapter);
    }

    @Override
    public void deleteChapter(Long id) {
        if (courseChapterMapper.selectById(id) == null) throw new BusinessException(404, "章节不存在");
        courseChapterMapper.deleteById(id);
    }

    // ================================================================
    // 落地页配置
    // ================================================================

    @Override
    public com.aicourse.dto.response.LandingResponse getLanding() {
        LandingConfig config = activeLanding();
        if (config == null) throw new BusinessException(404, "落地页配置未找到");
        return toLandingResponse(config);
    }

    @Override
    public com.aicourse.dto.response.LandingResponse updateLanding(Long id, LandingConfig req) {
        LandingConfig config = landingConfigMapper.selectById(id);
        if (config == null) throw new BusinessException(404, "落地页配置未找到");
        if (req.getTitle() != null) config.setTitle(req.getTitle());
        if (req.getSubtitle() != null) config.setSubtitle(req.getSubtitle());
        if (req.getSellPoints() != null) config.setSellPoints(req.getSellPoints());
        if (req.getTargetAudience() != null) config.setTargetAudience(req.getTargetAudience());
        if (req.getLearningOutcomes() != null) config.setLearningOutcomes(req.getLearningOutcomes());
        if (req.getTeacherName() != null) config.setTeacherName(req.getTeacherName());
        if (req.getTeacherAvatar() != null) config.setTeacherAvatar(req.getTeacherAvatar());
        if (req.getTeacherTitle() != null) config.setTeacherTitle(req.getTeacherTitle());
        if (req.getTeacherDesc() != null) config.setTeacherDesc(req.getTeacherDesc());
        if (req.getTrialReminderText() != null) config.setTrialReminderText(req.getTrialReminderText());
        if (req.getIsActive() != null) config.setIsActive(req.getIsActive());
        landingConfigMapper.updateById(config);
        return toLandingResponse(config);
    }

    // ================================================================
    // 试听课管理
    // ================================================================

    @Override
    public PageResult<TrialLessonResponse> listTrialLessons(int page, int size) {
        IPage<TrialLesson> iPage = trialLessonMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<TrialLesson>().orderByAsc(TrialLesson::getSortOrder));
        List<TrialLessonResponse> records = iPage.getRecords().stream()
                .map(this::toTrialLessonResponse).collect(Collectors.toList());
        return new PageResult<>(records, iPage.getTotal(), page, size);
    }

    @Override
    public TrialLessonResponse addTrialLesson(SaveTrialLessonRequest req) {
        TrialLesson lesson = buildTrialLesson(new TrialLesson(), req);
        trialLessonMapper.insert(lesson);
        return toTrialLessonResponse(lesson);
    }

    @Override
    public TrialLessonResponse updateTrialLesson(Long id, SaveTrialLessonRequest req) {
        TrialLesson lesson = trialLessonMapper.selectById(id);
        if (lesson == null) throw new BusinessException(404, "试听课不存在");
        buildTrialLesson(lesson, req);
        trialLessonMapper.updateById(lesson);
        return toTrialLessonResponse(lesson);
    }

    @Override
    public void deleteTrialLesson(Long id) {
        TrialLesson lesson = trialLessonMapper.selectById(id);
        if (lesson == null) throw new BusinessException(404, "试听课不存在");
        lesson.setStatus(0);
        trialLessonMapper.updateById(lesson);
    }

    // ================================================================
    // 优惠券管理
    // ================================================================

    @Override
    public PageResult<CouponResponse> listCoupons(int page, int size) {
        IPage<Coupon> iPage = couponMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getId));
        List<CouponResponse> records = iPage.getRecords().stream()
                .map(c -> toCouponResponse(c, false)).collect(Collectors.toList());
        return new PageResult<>(records, iPage.getTotal(), page, size);
    }

    @Override
    public CouponResponse addCoupon(SaveCouponRequest req) {
        Coupon coupon = buildCoupon(new Coupon(), req);
        couponMapper.insert(coupon);
        return toCouponResponse(coupon, false);
    }

    @Override
    public CouponResponse updateCoupon(Long id, SaveCouponRequest req) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) throw new BusinessException(404, "优惠券不存在");
        buildCoupon(coupon, req);
        couponMapper.updateById(coupon);
        return toCouponResponse(coupon, false);
    }

    @Override
    public void disableCoupon(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) throw new BusinessException(404, "优惠券不存在");
        coupon.setStatus(0);
        couponMapper.updateById(coupon);
    }

    @Override
    public void resetCouponClaims() {
        // 清空所有领取记录
        userCouponMapper.delete(null);
        // 重置所有优惠券的已领取数和剩余数
        List<Coupon> all = couponMapper.selectList(null);
        for (Coupon c : all) {
            c.setClaimedCount(0);
            c.setRemainCount(c.getTotalCount() != null && c.getTotalCount() >= 0 ? c.getTotalCount() : null);
            couponMapper.updateById(c);
        }
        log.info("[优惠券] 管理员重置了所有领取记录");
    }

    // ================================================================
    // 订单管理
    // ================================================================

    @Override
    public PageResult<OrderDetailResponse> listOrders(int page, int size, String channel) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreatedAt);
        if (StringUtils.hasText(channel)) wrapper.eq(Order::getChannel, channel);
        IPage<Order> iPage = orderMapper.selectPage(new Page<>(page, size), wrapper);
        List<OrderDetailResponse> records = iPage.getRecords().stream()
                .map(this::toOrderDetailResponse).collect(Collectors.toList());
        return new PageResult<>(records, iPage.getTotal(), page, size);
    }

    // ================================================================
    // 评价管理
    // ================================================================

    @Override
    public List<ReviewResponse> listReviews() {
        return reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().orderByAsc(Review::getSortOrder))
                .stream().map(this::toReviewResponse).collect(Collectors.toList());
    }

    @Override
    public ReviewResponse addReview(SaveReviewRequest req) {
        Review review = buildReview(new Review(), req);
        reviewMapper.insert(review);
        return toReviewResponse(review);
    }

    @Override
    public ReviewResponse updateReview(Long id, SaveReviewRequest req) {
        Review review = reviewMapper.selectById(id);
        if (review == null) throw new BusinessException(404, "评价不存在");
        buildReview(review, req);
        reviewMapper.updateById(review);
        return toReviewResponse(review);
    }

    @Override
    public void deleteReview(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) throw new BusinessException(404, "评价不存在");
        review.setIsShow(0);
        reviewMapper.updateById(review);
    }

    // ================================================================
    // 二维码管理
    // ================================================================

    @Override
    public List<QrcodeResponse> listQrcodes() {
        return qrcodeMapper.selectList(
                new LambdaQueryWrapper<Qrcode>().orderByAsc(Qrcode::getSortOrder))
                .stream().map(this::toQrcodeResponse).collect(Collectors.toList());
    }

    @Override
    public QrcodeResponse addQrcode(SaveQrcodeRequest req) {
        Qrcode qrcode = buildQrcode(new Qrcode(), req);
        qrcodeMapper.insert(qrcode);
        return toQrcodeResponse(qrcode);
    }

    @Override
    public QrcodeResponse updateQrcode(Long id, SaveQrcodeRequest req) {
        Qrcode qrcode = qrcodeMapper.selectById(id);
        if (qrcode == null) throw new BusinessException(404, "二维码不存在");
        buildQrcode(qrcode, req);
        qrcodeMapper.updateById(qrcode);
        return toQrcodeResponse(qrcode);
    }

    @Override
    public void deleteQrcode(Long id) {
        if (qrcodeMapper.selectById(id) == null) throw new BusinessException(404, "二维码不存在");
        qrcodeMapper.deleteById(id);
    }

    // ================================================================
    // Excel 导出
    // ================================================================

    @Override
    public List<UserExportVO> exportUsers(String keyword, String channel) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getNickname, keyword).or().like(User::getPhone, keyword));
        }
        if (StringUtils.hasText(channel)) {
            wrapper.eq(User::getChannel, channel);
        }
        return userMapper.selectList(wrapper).stream()
                .map(u -> UserExportVO.builder()
                        .id(u.getId()).nickname(u.getNickname()).phone(u.getPhone())
                        .wechatId(u.getWechatId()).channel(u.getChannel())
                        .createdAt(u.getCreatedAt()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<UserExportVO> exportLeads(String channel, Integer followStatus) {
        LambdaQueryWrapper<LeadContact> wrapper = new LambdaQueryWrapper<LeadContact>()
                .orderByDesc(LeadContact::getCreatedAt);
        if (StringUtils.hasText(channel)) {
            wrapper.eq(LeadContact::getChannel, channel);
        }
        if (followStatus != null) {
            wrapper.eq(LeadContact::getFollowStatus, followStatus);
        }
        return leadContactMapper.selectList(wrapper).stream()
                .map(l -> UserExportVO.builder()
                        .id(l.getId())
                        .phone(l.getPhone())
                        .wechatId(l.getWechatId())
                        .channel(l.getChannel())
                        .createdAt(l.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderExportVO> exportOrders(String channel) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreatedAt);
        if (StringUtils.hasText(channel)) {
            wrapper.eq(Order::getChannel, channel);
        }
        return orderMapper.selectList(wrapper).stream()
                .map(o -> OrderExportVO.builder()
                        .orderNo(o.getOrderNo()).originalPrice(o.getOriginalPrice())
                        .discountAmount(o.getDiscountAmount()).finalPrice(o.getFinalPrice())
                        .phone(o.getPhone()).wechatId(o.getWechatId())
                        .channel(o.getChannel()).remark(o.getRemark())
                        .createdAt(o.getCreatedAt()).build())
                .collect(Collectors.toList());
    }

    // ================================================================
    // 行为埋点查询
    // ================================================================

    @Override
    public PageResult<UserAction> listActions(int page, int size, String actionType, String channel) {
        LambdaQueryWrapper<UserAction> wrapper = new LambdaQueryWrapper<UserAction>()
                .orderByDesc(UserAction::getCreatedAt);
        if (StringUtils.hasText(actionType)) {
            wrapper.eq(UserAction::getActionType, actionType);
        }
        if (StringUtils.hasText(channel)) {
            wrapper.eq(UserAction::getChannel, channel);
        }
        Page<UserAction> p = userActionMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.<UserAction>builder()
                .records(p.getRecords())
                .total(p.getTotal())
                .page(page)
                .size(size)
                .build();
    }

    // ================================================================
    // 私有构建/转换方法
    // ================================================================

    private CourseConfig activeConfig() {
        return courseConfigMapper.selectOne(new LambdaQueryWrapper<CourseConfig>()
                .eq(CourseConfig::getIsActive, 1).orderByDesc(CourseConfig::getId).last("LIMIT 1"));
    }

    private LandingConfig activeLanding() {
        return landingConfigMapper.selectOne(new LambdaQueryWrapper<LandingConfig>()
                .eq(LandingConfig::getIsActive, 1).orderByDesc(LandingConfig::getId).last("LIMIT 1"));
    }

    private TrialLesson buildTrialLesson(TrialLesson lesson, SaveTrialLessonRequest req) {
        lesson.setTitle(req.getTitle());
        lesson.setSummary(req.getSummary());
        lesson.setCoverImage(req.getCoverImage());
        lesson.setVideoUrl(req.getVideoUrl());
        lesson.setDuration(req.getDuration() != null ? req.getDuration() : 0);
        lesson.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        lesson.setLessonType(req.getLessonType());
        lesson.setExternalLink(req.getExternalLink());
        lesson.setStatus(req.getStatus());
        return lesson;
    }

    private Coupon buildCoupon(Coupon coupon, SaveCouponRequest req) {
        coupon.setName(req.getName());
        coupon.setType(req.getType());
        coupon.setValue(req.getValue());
        coupon.setMaxAmount(req.getMaxAmount());
        coupon.setDescription(req.getDescription());
        int total = req.getTotalCount() != null ? req.getTotalCount() : -1;
        coupon.setTotalCount(total);
        int claimed = coupon.getClaimedCount() != null ? coupon.getClaimedCount() : 0;
        coupon.setClaimedCount(claimed);
        coupon.setRemainCount(total < 0 ? null : total - claimed);
        coupon.setStartTime(req.getStartTime());
        coupon.setEndTime(req.getEndTime());
        coupon.setStatus(req.getStatus());
        return coupon;
    }

    private Review buildReview(Review review, SaveReviewRequest req) {
        review.setStudentName(req.getStudentName());
        review.setAvatar(req.getAvatar());
        review.setRating(req.getRating());
        review.setContent(req.getContent());
        review.setTags(req.getTags());
        review.setProjectImageUrls(req.getProjectImageUrls());
        review.setEmploymentInfo(req.getEmploymentInfo());
        review.setWorkCaseUrls(req.getWorkCaseUrls());
        review.setIsShow(req.getIsShow() != null ? req.getIsShow() : 1);
        review.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        return review;
    }

    private Qrcode buildQrcode(Qrcode qrcode, SaveQrcodeRequest req) {
        qrcode.setName(req.getName());
        qrcode.setImageUrl(req.getImageUrl());
        qrcode.setTargetUrl(req.getTargetUrl());
        qrcode.setChannel(req.getChannel());
        qrcode.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        qrcode.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        return qrcode;
    }

    private UserInfoResponse toUserInfoResponse(User user) {
        return UserInfoResponse.builder()
                .id(user.getId()).nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl()).phone(user.getPhone())
                .wechatId(user.getWechatId()).channel(user.getChannel())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private CourseConfigResponse toCourseConfigResponse(CourseConfig c) {
        return CourseConfigResponse.builder()
                .id(c.getId()).courseName(c.getCourseName()).courseDesc(c.getCourseDesc())
                .price(c.getPrice()).originalPrice(c.getOriginalPrice()).targetUrl(c.getTargetUrl())
                .build();
    }

    private CourseChapterResponse toChapterResponse(CourseChapter c) {
        return CourseChapterResponse.builder()
                .id(c.getId()).chapterName(c.getChapterName())
                .lessonCount(c.getLessonCount()).duration(c.getDuration())
                .sortOrder(c.getSortOrder()).build();
    }

    private com.aicourse.dto.response.LandingResponse toLandingResponse(LandingConfig c) {
        return com.aicourse.dto.response.LandingResponse.builder()
                .id(c.getId()).title(c.getTitle()).subtitle(c.getSubtitle())
                .sellPoints(parseJsonArray(c.getSellPoints()))
                .targetAudience(c.getTargetAudience())
                .learningOutcomes(parseJsonArray(c.getLearningOutcomes()))
                .teacherName(c.getTeacherName()).teacherAvatar(c.getTeacherAvatar())
                .teacherTitle(c.getTeacherTitle()).teacherDesc(c.getTeacherDesc())
                .trialReminderText(StringUtils.hasText(c.getTrialReminderText())
                        ? c.getTrialReminderText() : "免费试听")
                .build();
    }

    private TrialLessonResponse toTrialLessonResponse(TrialLesson l) {
        return TrialLessonResponse.builder()
                .id(l.getId()).title(l.getTitle()).summary(l.getSummary())
                .coverImage(l.getCoverImage()).videoUrl(l.getVideoUrl())
                .duration(l.getDuration()).sortOrder(l.getSortOrder())
                .lessonType(l.getLessonType()).externalLink(l.getExternalLink())
                .build();
    }

    private CouponResponse toCouponResponse(Coupon c, boolean claimed) {
        return CouponResponse.builder()
                .id(c.getId()).name(c.getName()).type(c.getType())
                .value(c.getValue()).maxAmount(c.getMaxAmount())
                .description(c.getDescription()).remainCount(c.getRemainCount())
                .startTime(c.getStartTime()).endTime(c.getEndTime())
                .claimed(claimed).build();
    }

    private OrderDetailResponse toOrderDetailResponse(Order o) {
        return OrderDetailResponse.builder()
                .id(o.getId()).orderNo(o.getOrderNo())
                .originalPrice(o.getOriginalPrice())
                .discountAmount(o.getDiscountAmount())
                .finalPrice(o.getFinalPrice())
                .status(o.getStatus()).targetUrl(o.getTargetUrl())
                .channel(o.getChannel()).remark(o.getRemark())
                .createdAt(o.getCreatedAt()).build();
    }

    private ReviewResponse toReviewResponse(Review r) {
        List<String> tags = null;
        if (StringUtils.hasText(r.getTags())) {
            try { tags = JSONUtil.toList(r.getTags(), String.class); } catch (Exception ignored) {}
        }
        List<String> projectImageUrls = null;
        if (StringUtils.hasText(r.getProjectImageUrls())) {
            try { projectImageUrls = JSONUtil.toList(r.getProjectImageUrls(), String.class); } catch (Exception ignored) {}
        }
        List<String> workCaseUrls = null;
        if (StringUtils.hasText(r.getWorkCaseUrls())) {
            try { workCaseUrls = JSONUtil.toList(r.getWorkCaseUrls(), String.class); } catch (Exception ignored) {}
        }
        return ReviewResponse.builder()
                .id(r.getId()).studentName(r.getStudentName()).avatar(r.getAvatar())
                .rating(r.getRating()).content(r.getContent()).tags(tags)
                .projectImageUrls(projectImageUrls)
                .employmentInfo(r.getEmploymentInfo())
                .workCaseUrls(workCaseUrls)
                .build();
    }

    private QrcodeResponse toQrcodeResponse(Qrcode q) {
        return QrcodeResponse.builder()
                .id(q.getId()).name(q.getName()).imageUrl(q.getImageUrl())
                .targetUrl(q.getTargetUrl()).channel(q.getChannel())
                .sortOrder(q.getSortOrder()).build();
    }

    private List<String> parseJsonArray(String json) {
        if (!StringUtils.hasText(json)) return Collections.emptyList();
        try { return JSONUtil.toList(json, String.class); } catch (Exception e) { return Collections.emptyList(); }
    }
}
