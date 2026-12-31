package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户（登录账号），role 取值 ADMIN / TEACHER / STUDENT
 */
@Data
public class SysUser {

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String phone;
    private String email;
    /** 1 正常 0 停用 */
    private Integer status;
    /** 关联的业务主键：教师 id 或学生 id */
    private Long refId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
