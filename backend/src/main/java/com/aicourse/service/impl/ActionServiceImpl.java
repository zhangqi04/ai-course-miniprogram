package com.aicourse.service.impl;

import cn.hutool.json.JSONUtil;
import com.aicourse.common.constant.UserContext;
import com.aicourse.dto.request.ActionRequest;
import com.aicourse.entity.UserAction;
import com.aicourse.mapper.UserActionMapper;
import com.aicourse.service.ActionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户行为埋点业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActionServiceImpl implements ActionService {

    private final UserActionMapper userActionMapper;

    @Override
    public void record(Long userId, ActionRequest request, String channel) {
        if (!StringUtils.hasText(request.getActionType())) {
            log.warn("[行为埋点] actionType 为空，忽略本次上报");
            return;
        }

        UserAction action = new UserAction();
        action.setUserId(userId);
        action.setActionType(request.getActionType());
        action.setActionValue(
                StringUtils.hasText(request.getActionValue()) ? request.getActionValue() : ""
        );
        action.setPage(
                StringUtils.hasText(request.getPage()) ? request.getPage() : ""
        );
        // channel 优先使用 query param 传入的，其次使用 body 中的
        String effectiveChannel = StringUtils.hasText(channel) ? channel
                : (StringUtils.hasText(request.getChannel()) ? request.getChannel() : "");
        action.setChannel(effectiveChannel);

        // extraData 序列化为 JSON 字符串存储
        if (request.getExtraData() != null) {
            try {
                action.setExtraData(JSONUtil.toJsonStr(request.getExtraData()));
            } catch (Exception e) {
                log.warn("[行为埋点] extraData 序列化失败: {}", request.getExtraData());
            }
        }

        userActionMapper.insert(action);
        log.debug("[行为埋点] userId={}, actionType={}, page={}",
                userId, request.getActionType(), request.getPage());
    }
}
