package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师
 */
@Data
public class Teacher {

    private Long id;
    private String teacherNo;
    private String name;
    private String gender;
    /** 职称，如 教授 / 副教授 / 讲师 */
    private String title;
    private String college;
    private String phone;
    private String email;
    private Long userId;
    private LocalDateTime createTime;

    /** 关联查询字段：承担教学班数量 */
    private Integer offeringCount;
}
