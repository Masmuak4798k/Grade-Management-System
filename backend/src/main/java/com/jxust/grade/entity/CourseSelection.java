package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课记录
 */
@Data
public class CourseSelection {

    private Long id;
    private Long offeringId;
    private Long studentId;
    private LocalDateTime selectTime;
    /** 1 已选 0 已退课 */
    private Integer status;

    /** 关联查询字段 */
    private String studentNo;
    private String studentName;
    private String className;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String courseType;
    private String teacherName;
    private String semesterName;
    private String semesterCode;
    private String semesterId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    private Integer scoreStatus;
    private String scoreRemark;
    private Long scoreId;
}
