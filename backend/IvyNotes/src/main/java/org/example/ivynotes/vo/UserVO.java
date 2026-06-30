package org.example.ivynotes.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户信息响应 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
    private Integer status;
    private String roleCode;
    private String roleName;
    private LocalDateTime createTime;
}

