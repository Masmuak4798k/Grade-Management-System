package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Major;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.BaseDataService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 专业管理接口
 */
@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final BaseDataService baseDataService;

    public MajorController(BaseDataService baseDataService) {
        this.baseDataService = baseDataService;
    }

    @GetMapping
    public Result<List<Major>> list(@RequestParam(required = false) String keyword) {
        return Result.ok(baseDataService.listMajor(keyword));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Major major) {
        baseDataService.saveMajor(major);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteMajor(id);
        return Result.ok();
    }
}
