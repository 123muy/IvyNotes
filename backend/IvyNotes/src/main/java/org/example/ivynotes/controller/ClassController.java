package org.example.ivynotes.controller;

import jakarta.validation.Valid;
import org.example.ivynotes.aop.OperationLog;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.dto.ClassCreateParams;
import org.example.ivynotes.service.ClassService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 班级控制器
 */
@RestController
@RequestMapping("/api/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    /** 我的班级列表 */
    @GetMapping("/my")
    public Result<?> listMyClasses() {
        return Result.ok(classService.listMyClasses());
    }

    /** 教师管理的班级列表 */
    @GetMapping("/teacher")
    @PreAuthorize("hasAuthority('class:manage')")
    public Result<?> listClassesByTeacher() {
        return Result.ok(classService.listClassesByTeacher());
    }

    /** 班级详情（含学生列表） */
    @GetMapping("/{id}")
    public Result<?> getClassDetail(@PathVariable Long id) {
        return Result.ok(classService.getClassById(id));
    }

    /** 班级学生列表 */
    @GetMapping("/{id}/students")
    public Result<?> getClassStudents(@PathVariable Long id) {
        return Result.ok(classService.getClassById(id));
    }

    /** 创建班级 */
    @OperationLog("创建班级")
    @PostMapping
    @PreAuthorize("hasAuthority('class:manage')")
    public Result<?> createClass(@Valid @RequestBody ClassCreateParams params) {
        return Result.ok(classService.createClass(params));
    }

    /** 加入班级 */
    @OperationLog("加入班级")
    @PostMapping("/join")
    public Result<Void> joinClass(@RequestParam String inviteCode) {
        classService.joinClass(inviteCode);
        return Result.ok();
    }
}