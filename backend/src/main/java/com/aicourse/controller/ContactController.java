package com.aicourse.controller;

import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.SubmitContactRequest;
import com.aicourse.dto.response.Result;
import com.aicourse.entity.LeadContact;
import com.aicourse.mapper.LeadContactMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 用户留资（联系方式提交）接口
 * 需求说明书接口设计：POST /api/contacts
 */
@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final LeadContactMapper leadContactMapper;

    /**
     * 提交联系方式（留资）
     * POST /api/contacts
     * 无需登录即可提交
     */
    @PostMapping
    public Result<Void> submitContact(@RequestBody SubmitContactRequest req) {
        if (!StringUtils.hasText(req.getPhone()) && !StringUtils.hasText(req.getWechatId())) {
            return Result.fail(400, "请至少填写手机号或微信号");
        }

        LeadContact lead = new LeadContact();
        lead.setUserId(UserContext.getUserId()); // 已登录时有值，未登录为 null
        lead.setPhone(StringUtils.hasText(req.getPhone()) ? req.getPhone().trim() : null);
        lead.setWechatId(StringUtils.hasText(req.getWechatId()) ? req.getWechatId().trim() : null);
        lead.setLearningGoal(req.getLearningGoal());
        lead.setRemark(req.getRemark());
        lead.setPage(req.getPage() != null ? req.getPage() : "");
        lead.setChannel(req.getChannel() != null ? req.getChannel() : "");
        lead.setFollowStatus(0);

        leadContactMapper.insert(lead);
        return Result.ok();
    }
}
