package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程
 */
@Data
public class Course {

    private Long id;
    private String courseCode;
    private String courseName;
    /** 学分 */
    private BigDecimal credit;
    /** 学时 */
    private Integer hours;
    /** 必修 / 限选 / 任选 */
    private String courseType;
    private String college;
    /** 平时成绩占比，如 0.30 */
    private BigDecimal usualWeight;
    private String description;
    private LocalDateTime createTime;

    /** 关联查询字段：开设教学班数量 */
    private Integer offeringCount;
}
