package com.jxust.grade.dto;

import lombok.Data;

/**
 * 登录成功后返回的信息
 */
@Data
public class LoginResult {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long refId;
    /** 学生学号或教师工号，便于前端展示 */
    private String refNo;
}
