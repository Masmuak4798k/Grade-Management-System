package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩（与选课记录一对一）
 */
@Data
public class Score {

    private Long id;
    private Long selectionId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    /** 0 草稿 1 待审核 2 已通过 3 已驳回 */
    private Integer status;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
    private Long auditorId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
