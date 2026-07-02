package com.aicourse.service.impl;

import com.aicourse.common.exception.BusinessException;
import com.aicourse.entity.SourceChannel;
import com.aicourse.mapper.SourceChannelMapper;
import com.aicourse.service.SourceChannelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SourceChannelServiceImpl implements SourceChannelService {

    private final SourceChannelMapper sourceChannelMapper;

    @Override
    public List<SourceChannel> listAll() {
        return sourceChannelMapper.selectList(
                new LambdaQueryWrapper<SourceChannel>()
                        .orderByAsc(SourceChannel::getSortOrder));
    }

    @Override
    public List<SourceChannel> listActive() {
        return sourceChannelMapper.selectList(
                new LambdaQueryWrapper<SourceChannel>()
                        .eq(SourceChannel::getIsActive, 1)
                        .orderByAsc(SourceChannel::getSortOrder));
    }

    @Override
    public SourceChannel addChannel(SourceChannel channel) {
        // 检查 code 是否已存在
        SourceChannel exist = sourceChannelMapper.selectOne(
                new LambdaQueryWrapper<SourceChannel>().eq(SourceChannel::getCode, channel.getCode()));
        if (exist != null) {
            throw new BusinessException(400, "渠道编码已存在: " + channel.getCode());
        }
        if (channel.getSortOrder() == null) channel.setSortOrder(0);
        if (channel.getIsActive() == null) channel.setIsActive(1);
        sourceChannelMapper.insert(channel);
        log.info("[渠道管理] 新增渠道: {} ({})", channel.getName(), channel.getCode());
        return channel;
    }

    @Override
    public SourceChannel updateChannel(Long id, SourceChannel channel) {
        SourceChannel exist = sourceChannelMapper.selectById(id);
        if (exist == null) throw new BusinessException(404, "渠道不存在");
        if (channel.getName() != null) exist.setName(channel.getName());
        if (channel.getCode() != null) exist.setCode(channel.getCode());
        if (channel.getDescription() != null) exist.setDescription(channel.getDescription());
        if (channel.getSortOrder() != null) exist.setSortOrder(channel.getSortOrder());
        if (channel.getIsActive() != null) exist.setIsActive(channel.getIsActive());
        sourceChannelMapper.updateById(exist);
        log.info("[渠道管理] 更新渠道: {} ({})", exist.getName(), exist.getCode());
        return exist;
    }

    @Override
    public void deleteChannel(Long id) {
        SourceChannel exist = sourceChannelMapper.selectById(id);
        if (exist == null) throw new BusinessException(404, "渠道不存在");
        sourceChannelMapper.deleteById(id);
        log.info("[渠道管理] 删除渠道: {} ({})", exist.getName(), exist.getCode());
    }
}
