package com.aicourse.service;

import com.aicourse.entity.SourceChannel;

import java.util.List;

/**
 * 来源渠道管理
 */
public interface SourceChannelService {

    /** 获取所有渠道（管理端用） */
    List<SourceChannel> listAll();

    /** 获取启用的渠道列表（小程序端用） */
    List<SourceChannel> listActive();

    /** 新增渠道 */
    SourceChannel addChannel(SourceChannel channel);

    /** 更新渠道 */
    SourceChannel updateChannel(Long id, SourceChannel channel);

    /** 删除渠道 */
    void deleteChannel(Long id);
}
