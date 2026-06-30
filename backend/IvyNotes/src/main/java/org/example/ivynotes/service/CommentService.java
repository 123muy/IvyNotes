package org.example.ivynotes.service;

import org.example.ivynotes.dto.CommentCreateParams;
import org.example.ivynotes.vo.CommentVO;
import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {
    List<CommentVO> getCommentsByNoteId(Long noteId);
    CommentVO createComment(CommentCreateParams params);
    void deleteComment(Long id);
}

