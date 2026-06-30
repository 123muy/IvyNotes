package org.example.ivynotes.controller;

import jakarta.validation.Valid;
import org.example.ivynotes.aop.OperationLog;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.dto.NoteCreateParams;
import org.example.ivynotes.dto.NoteUpdateParams;
import org.example.ivynotes.service.NoteService;
import org.springframework.web.bind.annotation.*;

/**
 * 笔记控制器
 */
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    /** 笔记列表（分页 + 多条件筛选） */
    @GetMapping
    public Result<?> listNotes(@RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) String type,
                               @RequestParam(required = false) String subject,
                               @RequestParam(required = false) String keyword) {
        size = Math.min(size, 100);
        return Result.ok(noteService.listNotes(page, size, type, subject, keyword));
    }

    /** 我的笔记列表 */
    @GetMapping("/my")
    public Result<?> listMyNotes(@RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "10") int size) {
        size = Math.min(size, 100);
        return Result.ok(noteService.listMyNotes(page, size));
    }

    /** 笔记详情 */
    @GetMapping("/{id}")
    public Result<?> getNote(@PathVariable Long id) {
        return Result.ok(noteService.getNoteById(id));
    }

    /** 发布笔记 */
    @OperationLog("发布笔记")
    @PostMapping
    public Result<?> createNote(@Valid @RequestBody NoteCreateParams params) {
        return Result.ok(noteService.createNote(params));
    }

    /** 编辑笔记 */
    @OperationLog("编辑笔记")
    @PutMapping("/{id}")
    public Result<?> updateNote(@PathVariable Long id, @Valid @RequestBody NoteUpdateParams params) {
        return Result.ok(noteService.updateNote(id, params));
    }

    /** 删除笔记 */
    @OperationLog("删除笔记")
    @DeleteMapping("/{id}")
    public Result<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return Result.ok();
    }

    /** 收藏笔记 */
    @OperationLog("收藏笔记")
    @PostMapping("/{id}/star")
    public Result<Void> starNote(@PathVariable Long id) {
        noteService.starNote(id);
        return Result.ok();
    }
}