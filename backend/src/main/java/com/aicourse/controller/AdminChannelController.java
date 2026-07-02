package com.aicourse.controller;

import com.aicourse.entity.SourceChannel;
import com.aicourse.dto.response.Result;
import com.aicourse.service.SourceChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理端 - 来源渠道管理
 */
@RestController
@RequestMapping("/api/admin/channels")
@RequiredArgsConstructor
public class AdminChannelController {

    private final SourceChannelService sourceChannelService;

    /** 获取所有渠道 */
    @GetMapping
    public Result<List<SourceChannel>> listAll() {
        return Result.ok(sourceChannelService.listAll());
    }

    /** 新增渠道 */
    @PostMapping
    public Result<SourceChannel> addChannel(@Valid @RequestBody SourceChannel channel) {
        return Result.ok(sourceChannelService.addChannel(channel));
    }

    /** 更新渠道 */
    @PutMapping("/{id}")
    public Result<SourceChannel> updateChannel(@PathVariable Long id, @RequestBody SourceChannel channel) {
        return Result.ok(sourceChannelService.updateChannel(id, channel));
    }

    /** 删除渠道 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteChannel(@PathVariable Long id) {
        sourceChannelService.deleteChannel(id);
        return Result.ok();
    }
}
