package com.jxust.grade.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 单条成绩录入项
 */
@Data
public class ScoreItem {

    private Long selectionId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
}
