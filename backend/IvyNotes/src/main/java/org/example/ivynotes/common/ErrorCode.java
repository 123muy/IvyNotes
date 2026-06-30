package org.example.ivynotes.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一错误码枚举
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "success"),

    // HTTP 标准错误码
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 用户模块错误码 (1xxx)
    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    OLD_PASSWORD_ERROR(1004, "原密码错误"),

    // 笔记模块错误码 (11xx)
    NOTE_NOT_FOUND(1101, "笔记不存在"),

    // 评论模块错误码 (12xx)
    COMMENT_NOT_FOUND(1201, "评论不存在"),

    // 班级模块错误码 (13xx)
    CLASS_NOT_FOUND(1301, "班级不存在"),

    // 文件模块错误码 (14xx)
    FILE_TOO_LARGE(1401, "文件过大"),
    FILE_TYPE_ERROR(1402, "文件类型错误"),

    // 验证码错误码 (15xx)
    CAPTCHA_ERROR(1501, "验证码错误");

    private final int code;
    private final String message;
}