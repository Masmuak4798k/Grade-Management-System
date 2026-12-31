package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.BatchScoreRequest;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.OfferingService;
import com.jxust.grade.service.ScoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师工作台接口：我的教学班、学生名单、成绩录入与提交
 */
@RestController
@RequestMapping("/api/teacher")
@RequireRole("TEACHER")
public class TeacherWorkController {

    private final OfferingService offeringService;
    private final ScoreService scoreService;

    public TeacherWorkController(OfferingService offeringService, ScoreService scoreService) {
        this.offeringService = offeringService;
        this.scoreService = scoreService;
    }

    @GetMapping("/offerings")
    public Result<List<TeachingClass>> myOfferings(@RequestParam(required = false) Long semesterId) {
        return Result.ok(offeringService.listByTeacher(UserContext.refId(), semesterId));
    }

    @GetMapping("/offerings/{id}/students")
    public Result<List<CourseSelection>> students(@PathVariable Long id) {
        return Result.ok(scoreService.offeringStudents(id, UserContext.refId()));
    }

    @PostMapping("/scores/batch")
    public Result<Integer> saveScores(@RequestBody BatchScoreRequest request) {
        return Result.ok(scoreService.saveBatch(UserContext.refId(), request));
    }
}
