package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.entity.Message;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.mapper.MessageMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.service.MessageService;
import org.example.ivynotes.vo.MessageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息服务实现（基于数据库持久化）
 */
@Slf4j
@Service
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final SysUserMapper sysUserMapper;

    public MessageServiceImpl(MessageMapper messageMapper, SysUserMapper sysUserMapper) {
        this.messageMapper = messageMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public long getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getReceiverId, userId)
                        .eq(Message::getIsRead, false));
    }

    @Override
    public List<MessageVO> listMessages(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<Message> p = new Page<>(page, Math.min(size, 100));
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, userId)
                .orderByDesc(Message::getCreateTime);
        Page<Message> result = messageMapper.selectPage(p, wrapper);

        // 空结果集直接返回
        List<Message> records = result.getRecords();
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量加载发送者信息
        List<Long> senderIds = records.stream()
                .map(Message::getSenderId).distinct().collect(Collectors.toList());
        Map<Long, SysUser> senderMap;
        if (!senderIds.isEmpty()) {
            senderMap = sysUserMapper.selectBatchIds(senderIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, u -> u));
        } else {
            senderMap = Collections.emptyMap();
        }

        List<MessageVO> voList = new ArrayList<>();
        for (Message msg : records) {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setType(msg.getType());
            vo.setContent(msg.getContent());
            vo.setSenderId(msg.getSenderId());
            vo.setNoteId(msg.getNoteId());
            vo.setNoteTitle(msg.getNoteTitle());
            vo.setIsRead(msg.getIsRead());
            vo.setCreateTime(msg.getCreateTime());
            SysUser sender = senderMap.get(msg.getSenderId());
            if (sender != null) {
                vo.setSenderName(sender.getRealName());
            }
            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        messageMapper.update(null,
                new LambdaUpdateWrapper<Message>()
                        .eq(Message::getId, id)
                        .set(Message::getIsRead, true));
    }

    @Override
    @Transactional
    public void saveMessage(Message msg) {
        messageMapper.insert(msg);
    }
}