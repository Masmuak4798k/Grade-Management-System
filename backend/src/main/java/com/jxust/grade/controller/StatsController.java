package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/distribution")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Map<String, Object>>> distribution(@RequestParam Long offeringId) {
        return Result.ok(statsService.distribution(offeringId));
    }

    @GetMapping("/class-ranking")
    public Result<List<Map<String, Object>>> classRanking(@RequestParam Long classId) {
        return Result.ok(statsService.classRanking(classId));
    }

    @GetMapping("/course-average")
    public Result<List<Map<String, Object>>> courseAverage(@RequestParam(required = false) Long semesterId) {
        return Result.ok(statsService.courseAverage(semesterId));
    }

    @GetMapping("/fail-warning")
    @RequireRole({"ADMIN", "TEACHER"})
    public Result<List<Map<String, Object>>> failWarning(@RequestParam(required = false) Long semesterId,
                                                         @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(statsService.failWarning(semesterId, limit));
    }
}
