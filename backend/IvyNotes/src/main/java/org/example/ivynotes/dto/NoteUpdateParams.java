package org.example.ivynotes.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 编辑笔记粭鏃囶唶请求参数
 */
@Data
public class NoteUpdateParams {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    private String summary;
    private String subject;
    private String tags;
    private String cover;
    private Long classId;
    private Integer isPublic;
}

