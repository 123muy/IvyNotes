package org.example.ivynotes.controller;

import jakarta.validation.Valid;
import org.example.ivynotes.aop.OperationLog;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.dto.UpdatePasswordParams;
import org.example.ivynotes.dto.UserUpdateParams;
import org.example.ivynotes.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 获取当前用户信息 */
    @GetMapping("/me")
    public Result<?> getCurrentUser() {
        return Result.ok(userService.getCurrentUser());
    }

    /** 编辑个人资料 */
    @OperationLog("编辑个人资料")
    @PutMapping("/me")
    public Result<Void> updateProfile(@Valid @RequestBody UserUpdateParams params) {
        userService.updateProfile(params);
        return Result.ok();
    }

    /** 修改密码 */
    @OperationLog("修改密码")
    @PutMapping("/me/password")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordParams params) {
        userService.updatePassword(params);
        return Result.ok();
    }

    /** 获取用户信息（按ID）*/
    @GetMapping("/{id}")
    public Result<?> getUserById(@PathVariable Long id) {
        return Result.ok(userService.getUserById(id));
    }

    /** 用户列表（管理员）*/
    @GetMapping
    @PreAuthorize("hasAuthority('user:list')")
    public Result<?> listUsers(@RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) String keyword) {
        size = Math.min(size, 100);
        return Result.ok(userService.listUsers(page, size, keyword));
    }
}