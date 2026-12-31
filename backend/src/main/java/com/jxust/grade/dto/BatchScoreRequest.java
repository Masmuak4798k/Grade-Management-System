package com.jxust.grade.dto;

import lombok.Data;

import java.util.List;

/**
 * 批量成绩保存/提交请求
 */
@Data
public class BatchScoreRequest {

    private Long offeringId;
    /** true 表示提交审核，false 表示仅保存草稿 */
    private Boolean submit;
    private List<ScoreItem> items;
}
