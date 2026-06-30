package org.example.ivynotes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发表评论请求参数
 */
@Data
public class CommentCreateParams {
    @NotNull(message = "笔记ID不能为空")
    private Long noteId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    private Long parentId;
    private Long replyToUserId;
}

