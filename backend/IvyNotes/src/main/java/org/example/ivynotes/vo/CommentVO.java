package org.example.ivynotes.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 璇勮鍝嶅簲锛堟爲褰㈢粨鏋勶級
 */
@Data
public class CommentVO {
    private Long id;
    private Long noteId;
    private Long userId;
    private String username;
    private String userAvatar;
    private Long parentId;
    private Long replyToUserId;
    private String replyToUsername;
    private String content;
    private Integer likeCount;
    private LocalDateTime createTime;
    /** 子回复列表*/
    private List<CommentVO> children;
}

