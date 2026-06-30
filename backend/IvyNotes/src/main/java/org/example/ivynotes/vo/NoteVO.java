package org.example.ivynotes.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 笔记详情响应
 */
@Data
public class NoteVO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String type;
    private String subject;
    private String tags;
    private String cover;
    private Long userId;
    private String authorName;
    private String authorAvatar;
    private Long classId;
    private String className;
    private Integer isPublic;
    private Integer starCount;
    private Integer commentCount;
    private Integer viewCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

