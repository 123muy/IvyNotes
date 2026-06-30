package org.example.ivynotes.controller;

import org.example.ivynotes.common.Result;
import org.example.ivynotes.service.StatsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 统计控制器 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /** 数据统计看板 */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('stats:view')")
    public Result<?> getDashboard() {
        return Result.ok(statsService.getDashboard());
    }
}

