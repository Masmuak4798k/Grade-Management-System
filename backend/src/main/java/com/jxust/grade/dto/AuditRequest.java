package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 成绩审核请求
 */
@Data
public class AuditRequest {

    /** APPROVE 通过 / REJECT 驳回 */
    @NotBlank(message = "审核动作不能为空")
    private String action;

    private String remark;
}
