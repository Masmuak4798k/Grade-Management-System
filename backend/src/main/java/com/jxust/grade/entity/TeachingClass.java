package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教学班（课程在某学期面向某行政班、由某教师授课的开课记录）
 */
@Data
public class TeachingClass {

    private Long id;
    private String offeringCode;
    private Long courseId;
    private Long teacherId;
    private Long classId;
    private Long semesterId;
    /** 上课地点 */
    private String location;
    /** 上课时间，如 周一 3-4 节 */
    private String schedule;
    private Integer maxStudents;
    /** 1 开放选课 0 关闭 */
    private Integer status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String courseCode;
    private String courseName;
    private String courseType;
    private java.math.BigDecimal credit;
    private java.math.BigDecimal usualWeight;
    private String teacherName;
    private String className;
    private String semesterName;
    private String semesterCode;
    /** 已选人数 */
    private Integer studentCount;
    /** 已录入成绩人数 */
    private Integer scoredCount;
}
