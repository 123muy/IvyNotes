package org.example.ivynotes.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息表(message)
 */
@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String type;
    private String content;
    private Long noteId;
    private String noteTitle;
    private Boolean isRead;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}