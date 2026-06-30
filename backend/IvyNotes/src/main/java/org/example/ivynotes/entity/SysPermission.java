package org.example.ivynotes.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统权限表(sys_permission)
 */
@Data
@TableName("sys_permission")
public class SysPermission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String permCode;
    private String permName;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

