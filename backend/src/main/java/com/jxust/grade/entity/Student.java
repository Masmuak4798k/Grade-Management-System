package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生
 */
@Data
public class Student {

    private Long id;
    private String studentNo;
    private String name;
    /** 男 / 女 */
    private String gender;
    private LocalDate birthDate;
    private Long classId;
    private Integer enrollYear;
    private String phone;
    private String email;
    private Long userId;
    /** 1 在读 0 离校 */
    private Integer status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String className;
    private String majorName;
    private Integer gradeYear;
}
