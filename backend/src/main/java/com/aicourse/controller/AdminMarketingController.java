package com.aicourse.controller;

import com.aicourse.dto.request.admin.SaveCouponRequest;
import com.aicourse.dto.request.admin.SaveQrcodeRequest;
import com.aicourse.dto.request.admin.SaveReviewRequest;
import com.aicourse.dto.response.CouponResponse;
import com.aicourse.dto.response.PageResult;
import com.aicourse.dto.response.QrcodeResponse;
import com.aicourse.dto.response.Result;
import com.aicourse.dto.response.ReviewResponse;
import com.aicourse.service.AdminMgmtService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理端营销管理接口（优惠券、评价、二维码）
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminMarketingController {

    private final AdminMgmtService adminMgmtService;

    // ---- 优惠券管理 ----

    /**
     * 优惠券列表（分页）
     * GET /api/admin/coupons?page=1&size=20
     */
    @GetMapping("/coupons")
    public Result<PageResult<CouponResponse>> listCoupons(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(adminMgmtService.listCoupons(page, size));
    }

    /**
     * 新增优惠券
     * POST /api/admin/coupons
     */
    @PostMapping("/coupons")
    public Result<CouponResponse> addCoupon(@Valid @RequestBody SaveCouponRequest req) {
        return Result.ok(adminMgmtService.addCoupon(req));
    }

    /**
     * 更新优惠券
     * PUT /api/admin/coupons/{id}
     */
    @PutMapping("/coupons/{id}")
    public Result<CouponResponse> updateCoupon(
            @PathVariable Long id,
            @Valid @RequestBody SaveCouponRequest req) {
        return Result.ok(adminMgmtService.updateCoupon(id, req));
    }

    /**
     * 禁用优惠券
     * PUT /api/admin/coupons/{id}/disable
     */
    @PutMapping("/coupons/{id}/disable")
    public Result<Void> disableCoupon(@PathVariable Long id) {
        adminMgmtService.disableCoupon(id);
        return Result.ok();
    }

    /**
     * 重置所有优惠券领取记录
     * PUT /api/admin/coupons/reset-claims
     */
    @PutMapping("/coupons/reset-claims")
    public Result<Void> resetCouponClaims() {
        adminMgmtService.resetCouponClaims();
        return Result.ok();
    }

    // ---- 评价管理 ----

    /**
     * 评价列表
     * GET /api/admin/reviews
     */
    @GetMapping("/reviews")
    public Result<List<ReviewResponse>> listReviews() {
        return Result.ok(adminMgmtService.listReviews());
    }

    /**
     * 新增评价
     * POST /api/admin/reviews
     */
    @PostMapping("/reviews")
    public Result<ReviewResponse> addReview(@Valid @RequestBody SaveReviewRequest req) {
        return Result.ok(adminMgmtService.addReview(req));
    }

    /**
     * 更新评价
     * PUT /api/admin/reviews/{id}
     */
    @PutMapping("/reviews/{id}")
    public Result<ReviewResponse> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody SaveReviewRequest req) {
        return Result.ok(adminMgmtService.updateReview(id, req));
    }

    /**
     * 删除评价
     * DELETE /api/admin/reviews/{id}
     */
    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        adminMgmtService.deleteReview(id);
        return Result.ok();
    }

    // ---- 二维码管理 ----

    /**
     * 二维码列表
     * GET /api/admin/qrcodes
     */
    @GetMapping("/qrcodes")
    public Result<List<QrcodeResponse>> listQrcodes() {
        return Result.ok(adminMgmtService.listQrcodes());
    }

    /**
     * 新增二维码
     * POST /api/admin/qrcodes
     */
    @PostMapping("/qrcodes")
    public Result<QrcodeResponse> addQrcode(@Valid @RequestBody SaveQrcodeRequest req) {
        return Result.ok(adminMgmtService.addQrcode(req));
    }

    /**
     * 更新二维码
     * PUT /api/admin/qrcodes/{id}
     */
    @PutMapping("/qrcodes/{id}")
    public Result<QrcodeResponse> updateQrcode(
            @PathVariable Long id,
            @Valid @RequestBody SaveQrcodeRequest req) {
        return Result.ok(adminMgmtService.updateQrcode(id, req));
    }

    /**
     * 删除二维码
     * DELETE /api/admin/qrcodes/{id}
     */
    @DeleteMapping("/qrcodes/{id}")
    public Result<Void> deleteQrcode(@PathVariable Long id) {
        adminMgmtService.deleteQrcode(id);
        return Result.ok();
    }
}
