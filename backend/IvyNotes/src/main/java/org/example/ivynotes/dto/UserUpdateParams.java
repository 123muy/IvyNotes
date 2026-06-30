package org.example.ivynotes.dto;

import lombok.Data;

/**
 * 编辑个人信息请求参数
 */
@Data
public class UserUpdateParams {
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
}

