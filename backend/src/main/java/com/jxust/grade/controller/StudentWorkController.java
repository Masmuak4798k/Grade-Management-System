package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.entity.Student;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.security.UserContext;
import com.jxust.grade.service.SelectionService;
import com.jxust.grade.service.ScoreService;
import com.jxust.grade.service.StatsService;
import com.jxust.grade.service.StudentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 学生工作台接口：个人信息、选课、我的成绩、学分绩点
 */
@RestController
@RequestMapping("/api/student")
@RequireRole("STUDENT")
public class StudentWorkController {

    private final StudentService studentService;
    private final SelectionService selectionService;
    private final ScoreService scoreService;
    private final StatsService statsService;

    public StudentWorkController(StudentService studentService, SelectionService selectionService,
                                 ScoreService scoreService, StatsService statsService) {
        this.studentService = studentService;
        this.selectionService = selectionService;
        this.scoreService = scoreService;
        this.statsService = statsService;
    }

    private Long studentId() {
        return studentService.currentStudent(UserContext.userId()).getId();
    }

    @GetMapping("/profile")
    public Result<Student> profile() {
        return Result.ok(studentService.currentStudent(UserContext.userId()));
    }

    @GetMapping("/selectable")
    public Result<List<Map<String, Object>>> selectable(@RequestParam(required = false) Long semesterId) {
        return Result.ok(selectionService.selectable(studentId(), semesterId));
    }

    @GetMapping("/selections")
    public Result<List<CourseSelection>> selections(@RequestParam(required = false) Long semesterId) {
        return Result.ok(selectionService.mySelections(studentId(), semesterId));
    }

    @PostMapping("/selections/{offeringId}")
    public Result<Void> select(@PathVariable Long offeringId) {
        selectionService.select(studentId(), offeringId);
        return Result.ok();
    }

    @DeleteMapping("/selections/{selectionId}")
    public Result<Void> drop(@PathVariable Long selectionId) {
        selectionService.drop(studentId(), selectionId);
        return Result.ok();
    }

    @GetMapping("/scores")
    public Result<List<CourseSelection>> scores(@RequestParam(required = false) Long semesterId) {
        return Result.ok(scoreService.studentScores(studentId(), semesterId));
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(statsService.studentSummary(studentId()));
    }
}
