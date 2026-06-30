package org.example.ivynotes.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发布笔记请求参数
 */
@Data
public class NoteCreateParams {
    @NotBlank(message = "鏍囬涓嶈兘涓虹┖")
    private String title;

    @NotBlank(message = "鍐呭涓嶈兘涓虹┖")
    private String content;

    private String summary;
    private String type;
    private String subject;
    private String tags;
    private String cover;
    private Long classId;
    private Integer isPublic;
}

