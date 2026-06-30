package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.dto.CommentCreateParams;
import org.example.ivynotes.entity.Comment;
import org.example.ivynotes.entity.Message;
import org.example.ivynotes.entity.Note;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.mapper.CommentMapper;
import org.example.ivynotes.mapper.NoteMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.service.CommentService;
import org.example.ivynotes.service.MessageService;
import org.example.ivynotes.vo.CommentVO;
import org.example.ivynotes.vo.MessageVO;
import org.example.ivynotes.websocket.MessageHandler;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论服务实现（含 WebSocket 实时推送 + 数据库持久化）
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final SysUserMapper sysUserMapper;
    private final NoteMapper noteMapper;
    private final MessageHandler messageHandler;
    private final MessageService messageService;

    public CommentServiceImpl(CommentMapper commentMapper, SysUserMapper sysUserMapper,
                              NoteMapper noteMapper, MessageHandler messageHandler,
                              MessageService messageService) {
        this.commentMapper = commentMapper;
        this.sysUserMapper = sysUserMapper;
        this.noteMapper = noteMapper;
        this.messageHandler = messageHandler;
        this.messageService = messageService;
    }

    @Override
    public List<CommentVO> getCommentsByNoteId(Long noteId) {
        List<Comment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getNoteId, noteId)
                        .eq(Comment::getStatus, 1)
                        .orderByAsc(Comment::getCreateTime));

        // 批量加载用户信息（避免 N+1）
        List<Long> userIds = comments.stream().map(Comment::getUserId).distinct().collect(Collectors.toList());
        comments.stream().filter(c -> c.getReplyToUserId() != null)
                .map(Comment::getReplyToUserId).distinct().forEach(userIds::add);
        userIds = userIds.stream().distinct().collect(Collectors.toList());

        Map<Long, SysUser> userMap;
        if (userIds.isEmpty()) {
            userMap = Map.of();
        } else {
            userMap = sysUserMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, u -> u));
        }

        List<CommentVO> voList = comments.stream()
                .map(c -> toVO(c, userMap))
                .collect(Collectors.toList());

        Map<Long, List<CommentVO>> childrenMap = voList.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(CommentVO::getParentId));

        List<CommentVO> roots = new ArrayList<>();
        for (CommentVO vo : voList) {
            if (vo.getParentId() == null) {
                vo.setChildren(childrenMap.getOrDefault(vo.getId(), new ArrayList<>()));
                roots.add(vo);
            }
        }
        return roots;
    }

    @Override
    @Transactional
    public CommentVO createComment(CommentCreateParams params) {
        Long userId = SecurityUtils.getCurrentUserId();
        String currentUserName = SecurityUtils.getCurrentRealName();

        Comment comment = new Comment();
        comment.setNoteId(params.getNoteId());
        comment.setUserId(userId);
        comment.setParentId(params.getParentId());
        comment.setReplyToUserId(params.getReplyToUserId());
        comment.setContent(params.getContent());
        comment.setLikeCount(0);
        comment.setStatus(1);
        commentMapper.insert(comment);

        // 更新笔记评论数
        noteMapper.incrCommentCount(params.getNoteId());

        // WebSocket 实时推送给笔记作者 + 持久化消息
        Note note = noteMapper.selectById(params.getNoteId());
        if (note != null && !note.getUserId().equals(userId)) {
            // 持久化到数据库
            Message dbMsg = new Message();
            dbMsg.setSenderId(userId);
            dbMsg.setReceiverId(note.getUserId());
            dbMsg.setType("COMMENT");
            dbMsg.setContent(params.getContent());
            dbMsg.setNoteId(params.getNoteId());
            dbMsg.setNoteTitle(note.getTitle());
            dbMsg.setIsRead(false);
            messageService.saveMessage(dbMsg);

            // WebSocket 实时推送
            MessageVO wsMsg = new MessageVO();
            wsMsg.setId(dbMsg.getId());
            wsMsg.setType("COMMENT");
            wsMsg.setSenderId(userId);
            wsMsg.setSenderName(currentUserName);
            wsMsg.setContent(params.getContent());
            wsMsg.setNoteId(params.getNoteId());
            wsMsg.setNoteTitle(note.getTitle());
            wsMsg.setCreateTime(LocalDateTime.now());
            wsMsg.setIsRead(false);
            messageHandler.sendToUser(note.getUserId(), wsMsg);
        }

        // 如果是回复评论，通知被回复者
        if (params.getReplyToUserId() != null && !params.getReplyToUserId().equals(userId)
                && (note == null || !params.getReplyToUserId().equals(note.getUserId()))) {
            String replyContent = "回复了你的评论：" + params.getContent();

            Message dbReplyMsg = new Message();
            dbReplyMsg.setSenderId(userId);
            dbReplyMsg.setReceiverId(params.getReplyToUserId());
            dbReplyMsg.setType("REPLY");
            dbReplyMsg.setContent(replyContent);
            dbReplyMsg.setNoteId(params.getNoteId());
            dbReplyMsg.setNoteTitle(note != null ? note.getTitle() : "");
            dbReplyMsg.setIsRead(false);
            messageService.saveMessage(dbReplyMsg);

            MessageVO replyWsMsg = new MessageVO();
            replyWsMsg.setId(dbReplyMsg.getId());
            replyWsMsg.setType("REPLY");
            replyWsMsg.setSenderId(userId);
            replyWsMsg.setSenderName(currentUserName);
            replyWsMsg.setContent(replyContent);
            replyWsMsg.setNoteId(params.getNoteId());
            replyWsMsg.setNoteTitle(note != null ? note.getTitle() : "");
            replyWsMsg.setCreateTime(LocalDateTime.now());
            replyWsMsg.setIsRead(false);
            messageHandler.sendToUser(params.getReplyToUserId(), replyWsMsg);
        }

        // 加载当前用户信息用于返回
        SysUser currentUser = sysUserMapper.selectById(userId);
        CommentVO result = new CommentVO();
        BeanUtils.copyProperties(comment, result);
        if (currentUser != null) {
            result.setUsername(currentUser.getRealName());
            result.setUserAvatar(currentUser.getAvatar());
        }

        log.info("评论发布成功: noteId={}, userId={}", params.getNoteId(), userId);
        return result;
    }

    @Override
    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null || comment.getStatus() == 0) {
            throw new BusinessException(ErrorCode.COMMENT_NOT_FOUND);
        }
        Long userId = SecurityUtils.getCurrentUserId();
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        commentMapper.deleteById(id);
        noteMapper.decrCommentCount(comment.getNoteId());
        log.info("评论删除成功: id={}", id);
    }

    private CommentVO toVO(Comment comment, Map<Long, SysUser> userMap) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);
        SysUser user = userMap.get(comment.getUserId());
        if (user != null) {
            vo.setUsername(user.getRealName());
            vo.setUserAvatar(user.getAvatar());
        }
        if (comment.getReplyToUserId() != null) {
            SysUser replyUser = userMap.get(comment.getReplyToUserId());
            if (replyUser != null) {
                vo.setReplyToUsername(replyUser.getRealName());
            }
        }
        return vo;
    }
}