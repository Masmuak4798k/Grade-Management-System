package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.BaseDataService;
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
 * 学期管理接口
 */
@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final BaseDataService baseDataService;

    public SemesterController(BaseDataService baseDataService) {
        this.baseDataService = baseDataService;
    }

    @GetMapping
    public Result<List<Semester>> list() {
        return Result.ok(baseDataService.listSemester());
    }

    @GetMapping("/current")
    public Result<Semester> current() {
        return Result.ok(baseDataService.currentSemester());
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Semester semester) {
        baseDataService.saveSemester(semester);
        return Result.ok();
    }

    @PutMapping("/{id}/current")
    @RequireRole("ADMIN")
    public Result<Void> setCurrent(@PathVariable Long id) {
        baseDataService.setCurrentSemester(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteSemester(id);
        return Result.ok();
    }
}
