package org.example.ivynotes.controller;

import jakarta.validation.Valid;
import org.example.ivynotes.aop.OperationLog;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.dto.CommentCreateParams;
import org.example.ivynotes.service.CommentService;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** 获取笔记评论（树形结构） */
    @GetMapping
    public Result<?> getComments(@RequestParam Long noteId) {
        return Result.ok(commentService.getCommentsByNoteId(noteId));
    }

    /** 发表评论 */
    @OperationLog("发表评论")
    @PostMapping
    public Result<?> createComment(@Valid @RequestBody CommentCreateParams params) {
        return Result.ok(commentService.createComment(params));
    }

    /** 删除评论 */
    @OperationLog("删除评论")
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.ok();
    }
}