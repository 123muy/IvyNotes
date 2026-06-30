package org.example.ivynotes.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户-班级关联表 user_class
 */
@Data
@TableName("user_class")
public class UserClass {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long classId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

