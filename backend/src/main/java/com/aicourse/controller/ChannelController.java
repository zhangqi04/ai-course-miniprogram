package com.aicourse.controller;

import com.aicourse.entity.SourceChannel;
import com.aicourse.dto.response.Result;
import com.aicourse.service.SourceChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序端 - 获取来源渠道列表（无需登录）
 */
@RestController
@RequestMapping("/api/channels")
@RequiredArgsConstructor
public class ChannelController {

    private final SourceChannelService sourceChannelService;

    /** 获取启用的渠道列表，供用户选择 */
    @GetMapping
    public Result<List<SourceChannel>> listActive() {
        return Result.ok(sourceChannelService.listActive());
    }
}
