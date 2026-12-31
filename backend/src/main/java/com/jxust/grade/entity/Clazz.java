package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 行政班级
 */
@Data
public class Clazz {

    private Long id;
    private String className;
    /** 年级，如 2024 */
    private Integer gradeYear;
    private Long majorId;
    private String advisorName;
    private LocalDateTime createTime;

    /** 关联查询字段：所属专业名称 */
    private String majorName;
    /** 关联查询字段：班级人数 */
    private Integer studentCount;
}
