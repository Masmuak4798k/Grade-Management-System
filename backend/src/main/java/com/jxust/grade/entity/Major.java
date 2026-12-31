package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业
 */
@Data
public class Major {

    private Long id;
    private String majorCode;
    private String majorName;
    private String college;
    /** 学制（年） */
    private Integer duration;
    private LocalDateTime createTime;
}
