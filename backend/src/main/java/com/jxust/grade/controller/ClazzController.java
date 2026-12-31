package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.entity.Clazz;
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
 * 班级管理接口
 */
@RestController
@RequestMapping("/api/classes")
public class ClazzController {

    private final BaseDataService baseDataService;

    public ClazzController(BaseDataService baseDataService) {
        this.baseDataService = baseDataService;
    }

    @GetMapping
    public Result<List<Clazz>> list(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long majorId) {
        return Result.ok(baseDataService.listClazz(keyword, majorId));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody Clazz clazz) {
        baseDataService.saveClazz(clazz);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        baseDataService.deleteClazz(id);
        return Result.ok();
    }
}
