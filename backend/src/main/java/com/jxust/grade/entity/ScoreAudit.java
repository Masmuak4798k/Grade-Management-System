package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩审核流水
 */
@Data
public class ScoreAudit {

    private Long id;
    private Long scoreId;
    private Long auditorId;
    /** APPROVE 通过 / REJECT 驳回 */
    private String action;
    private String remark;
    private LocalDateTime auditTime;

    /** 关联查询字段 */
    private String auditorName;
}
