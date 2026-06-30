package org.example.ivynotes.controller;

import org.example.ivynotes.common.Result;
import org.example.ivynotes.service.MessageService;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** 未读消息数 */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        return Result.ok(messageService.getUnreadCount());
    }

    /** 消息列表 */
    @GetMapping
    public Result<?> listMessages(@RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "20") int size) {
        size = Math.min(size, 100);
        return Result.ok(messageService.listMessages(page, size));
    }

    /** 标记为已读 */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.ok();
    }
}