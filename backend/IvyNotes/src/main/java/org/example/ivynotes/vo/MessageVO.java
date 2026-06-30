package org.example.ivynotes.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息响应 VO
 */
@Data
public class MessageVO {
    private Long id;
    private String type;
    private String title;
    private String content;

    // 发送者
    private Long senderId;
    private String senderName;

    // 兼容旧字段
    private Long fromUserId;
    private String fromUsername;

    // 关联信息
    private Long noteId;
    private String noteTitle;
    private Long relatedId;

    private Boolean isRead;
    private Integer status; // 0=未读, 1=已读
    private LocalDateTime createTime;
}