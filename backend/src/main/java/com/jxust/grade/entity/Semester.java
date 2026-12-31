package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学期
 */
@Data
public class Semester {

    private Long id;
    /** 学期代码，如 2026-2027-1 */
    private String semesterCode;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    /** 是否当前学期：1 是 0 否 */
    private Integer isCurrent;
    private LocalDateTime createTime;
}
