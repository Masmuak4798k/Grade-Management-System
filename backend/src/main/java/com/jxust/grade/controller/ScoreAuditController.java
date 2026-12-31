package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.Result;
import com.jxust.grade.dto.AuditRequest;
import com.jxust.grade.entity.ScoreAudit;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.ScoreService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 成绩审核接口（教务管理员）
 */
@RestController
@RequestMapping("/api/scores")
@RequireRole("ADMIN")
public class ScoreAuditController {

    private final ScoreService scoreService;

    public ScoreAuditController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping
    public Result<Map<String, Object>> page(PageQuery query, @RequestParam(required = false) Integer status) {
        return Result.ok(scoreService.auditPage(query, status));
    }

    @PostMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        scoreService.audit(id, UserContext.userId(), request);
        return Result.ok();
    }

    @GetMapping("/{id}/logs")
    public Result<List<ScoreAudit>> logs(@PathVariable Long id) {
        return Result.ok(scoreService.auditLogs(id));
    }
}
