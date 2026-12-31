package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.TeacherService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师信息管理接口
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public Result<PageResult<Teacher>> page(PageQuery query) {
        return Result.ok(teacherService.page(query));
    }

    @GetMapping("/all")
    public Result<List<Teacher>> all() {
        return Result.ok(teacherService.listAll());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> create(@RequestBody Teacher teacher) {
        teacherService.create(teacher);
        return Result.ok();
    }

    @PutMapping
    @RequireRole("ADMIN")
    public Result<Void> update(@RequestBody Teacher teacher) {
        teacherService.update(teacher);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return Result.ok();
    }

    @PutMapping("/{id}/password/reset")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id) {
        teacherService.resetPassword(id);
        return Result.ok();
    }
}
