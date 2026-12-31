package com.jxust.grade.controller;

import com.jxust.grade.common.PageQuery;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.Result;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.security.RequireRole;
import com.jxust.grade.service.OfferingService;
import com.jxust.grade.service.SelectionService;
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
 * 教学班（开课）管理接口
 */
@RestController
@RequestMapping("/api/offerings")
public class OfferingController {

    private final OfferingService offeringService;
    private final SelectionService selectionService;

    public OfferingController(OfferingService offeringService, SelectionService selectionService) {
        this.offeringService = offeringService;
        this.selectionService = selectionService;
    }

    @GetMapping
    public Result<PageResult<TeachingClass>> page(PageQuery query,
                                                  @RequestParam(required = false) Long semesterId,
                                                  @RequestParam(required = false) Long teacherId,
                                                  @RequestParam(required = false) Long classId) {
        return Result.ok(offeringService.page(query, semesterId, teacherId, classId));
    }

    @GetMapping("/{id}")
    public Result<TeachingClass> detail(@PathVariable Long id) {
        return Result.ok(offeringService.detail(id));
    }

    @GetMapping("/{id}/students")
    public Result<List<CourseSelection>> students(@PathVariable Long id) {
        return Result.ok(selectionService.offeringStudents(id));
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<Void> save(@RequestBody TeachingClass offering) {
        offeringService.save(offering);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Long id) {
        offeringService.delete(id);
        return Result.ok();
    }
}
