-- ============================================================
-- 大学成绩管理系统 数据库建表脚本（第 1 步）
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS `grade_system`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `grade_system`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `score_audit`;
DROP TABLE IF EXISTS `score`;
DROP TABLE IF EXISTS `course_selection`;
DROP TABLE IF EXISTS `teaching_class`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `semester`;
DROP TABLE IF EXISTS `student`;
DROP TABLE IF EXISTS `teacher`;
DROP TABLE IF EXISTS `clazz`;
DROP TABLE IF EXISTS `major`;
DROP TABLE IF EXISTS `sys_user`;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 系统用户表：登录账号与角色
-- ------------------------------------------------------------
CREATE TABLE `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号（学生=学号，教师=工号）',
    `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    `real_name`   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    `role`        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    `phone`       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100)          DEFAULT NULL COMMENT '邮箱',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常 0 停用',
    `ref_id`      BIGINT                DEFAULT NULL COMMENT '关联业务主键（教师 id / 学生 id）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_role` (`role`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ------------------------------------------------------------
-- 2. 专业表
-- ------------------------------------------------------------
CREATE TABLE `major` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `major_code`  VARCHAR(20) NOT NULL COMMENT '专业代码',
    `major_name`  VARCHAR(50) NOT NULL COMMENT '专业名称',
    `college`     VARCHAR(50)          DEFAULT NULL COMMENT '所属学院',
    `duration`    INT                  DEFAULT 4 COMMENT '学制（年）',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_major_code` (`major_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业表';

-- ------------------------------------------------------------
-- 3. 行政班级表
-- ------------------------------------------------------------
CREATE TABLE `clazz` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `class_name`   VARCHAR(50) NOT NULL COMMENT '班级名称，如 计算机2301班',
    `grade_year`   INT         NOT NULL COMMENT '年级，如 2024',
    `major_id`     BIGINT      NOT NULL COMMENT '所属专业',
    `advisor_name` VARCHAR(50)          DEFAULT NULL COMMENT '班主任',
    `create_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_name` (`class_name`),
    KEY `idx_class_major` (`major_id`),
    CONSTRAINT `fk_class_major` FOREIGN KEY (`major_id`) REFERENCES `major` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '行政班级表';

-- ------------------------------------------------------------
-- 4. 学生表
-- ------------------------------------------------------------
CREATE TABLE `student` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `student_no`  VARCHAR(20) NOT NULL COMMENT '学号',
    `name`        VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender`      VARCHAR(4)           DEFAULT '男' COMMENT '性别',
    `birth_date`  DATE                 DEFAULT NULL COMMENT '出生日期',
    `class_id`    BIGINT      NOT NULL COMMENT '所属班级',
    `enroll_year` INT                  DEFAULT NULL COMMENT '入学年份',
    `phone`       VARCHAR(20)          DEFAULT NULL COMMENT '联系电话',
    `email`       VARCHAR(100)         DEFAULT NULL COMMENT '邮箱',
    `user_id`     BIGINT               DEFAULT NULL COMMENT '关联登录账号',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1 在读 0 离校',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    KEY `idx_student_class` (`class_id`),
    KEY `idx_student_user` (`user_id`),
    CONSTRAINT `fk_student_class` FOREIGN KEY (`class_id`) REFERENCES `clazz` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生表';

-- ------------------------------------------------------------
-- 5. 教师表
-- ------------------------------------------------------------
CREATE TABLE `teacher` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `teacher_no`  VARCHAR(20) NOT NULL COMMENT '工号',
    `name`        VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender`      VARCHAR(4)           DEFAULT '男' COMMENT '性别',
    `title`       VARCHAR(20)          DEFAULT NULL COMMENT '职称',
    `college`     VARCHAR(50)          DEFAULT NULL COMMENT '所属学院',
    `phone`       VARCHAR(20)          DEFAULT NULL COMMENT '联系电话',
    `email`       VARCHAR(100)         DEFAULT NULL COMMENT '邮箱',
    `user_id`     BIGINT               DEFAULT NULL COMMENT '关联登录账号',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_teacher_no` (`teacher_no`),
    KEY `idx_teacher_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师表';

-- ------------------------------------------------------------
-- 6. 课程表
-- ------------------------------------------------------------
CREATE TABLE `course` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `course_code`  VARCHAR(20)  NOT NULL COMMENT '课程代码',
    `course_name`  VARCHAR(80)  NOT NULL COMMENT '课程名称',
    `credit`       DECIMAL(3, 1) NOT NULL COMMENT '学分',
    `hours`        INT                   DEFAULT 48 COMMENT '学时',
    `course_type`  VARCHAR(10)  NOT NULL DEFAULT '必修' COMMENT '课程性质：必修/限选/任选',
    `college`      VARCHAR(50)           DEFAULT NULL COMMENT '开课学院',
    `usual_weight` DECIMAL(3, 2) NOT NULL DEFAULT 0.30 COMMENT '平时成绩占比',
    `description`  VARCHAR(200)          DEFAULT NULL COMMENT '课程简介',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_code` (`course_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程表';

-- ------------------------------------------------------------
-- 7. 学期表
-- ------------------------------------------------------------
CREATE TABLE `semester` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `semester_code` VARCHAR(20) NOT NULL COMMENT '学期代码，如 2026-2027-1',
    `semester_name` VARCHAR(50) NOT NULL COMMENT '学期名称，如 2026-2027学年第一学期',
    `start_date`    DATE                 DEFAULT NULL COMMENT '开始日期',
    `end_date`      DATE                 DEFAULT NULL COMMENT '结束日期',
    `is_current`    TINYINT     NOT NULL DEFAULT 0 COMMENT '是否当前学期：1 是 0 否',
    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_semester_code` (`semester_code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学期表';

-- ------------------------------------------------------------
-- 8. 教学班表（开课记录）
-- ------------------------------------------------------------
CREATE TABLE `teaching_class` (
    `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `offering_code` VARCHAR(50) NOT NULL COMMENT '教学班编号',
    `course_id`     BIGINT      NOT NULL COMMENT '课程',
    `teacher_id`    BIGINT      NOT NULL COMMENT '授课教师',
    `class_id`      BIGINT      NOT NULL COMMENT '面向行政班',
    `semester_id`   BIGINT      NOT NULL COMMENT '开课学期',
    `location`      VARCHAR(50)          DEFAULT NULL COMMENT '上课地点',
    `schedule`      VARCHAR(50)          DEFAULT NULL COMMENT '上课时间',
    `max_students`  INT         NOT NULL DEFAULT 60 COMMENT '容量上限',
    `status`        TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1 开放选课 0 关闭',
    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_offering_code` (`offering_code`),
    KEY `idx_offering_course` (`course_id`),
    KEY `idx_offering_teacher` (`teacher_id`),
    KEY `idx_offering_class` (`class_id`),
    KEY `idx_offering_semester` (`semester_id`),
    CONSTRAINT `fk_offering_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`),
    CONSTRAINT `fk_offering_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `teacher` (`id`),
    CONSTRAINT `fk_offering_class` FOREIGN KEY (`class_id`) REFERENCES `clazz` (`id`),
    CONSTRAINT `fk_offering_semester` FOREIGN KEY (`semester_id`) REFERENCES `semester` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教学班表';

-- ------------------------------------------------------------
-- 9. 选课表
-- ------------------------------------------------------------
CREATE TABLE `course_selection` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `offering_id` BIGINT   NOT NULL COMMENT '教学班',
    `student_id`  BIGINT   NOT NULL COMMENT '学生',
    `select_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    `status`      TINYINT  NOT NULL DEFAULT 1 COMMENT '状态：1 已选 0 已退课',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_selection` (`offering_id`, `student_id`),
    KEY `idx_selection_student` (`student_id`),
    CONSTRAINT `fk_selection_offering` FOREIGN KEY (`offering_id`) REFERENCES `teaching_class` (`id`),
    CONSTRAINT `fk_selection_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课表';

-- ------------------------------------------------------------
-- 10. 成绩表
-- ------------------------------------------------------------
CREATE TABLE `score` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `selection_id` BIGINT       NOT NULL COMMENT '选课记录',
    `usual_score` DECIMAL(5, 2)          DEFAULT NULL COMMENT '平时成绩',
    `exam_score`  DECIMAL(5, 2)          DEFAULT NULL COMMENT '期末成绩',
    `total_score` DECIMAL(5, 2)          DEFAULT NULL COMMENT '总评成绩',
    `grade_point` DECIMAL(3, 2)          DEFAULT NULL COMMENT '绩点',
    `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0 草稿 1 待审核 2 已通过 3 已驳回',
    `submit_time` DATETIME               DEFAULT NULL COMMENT '提交审核时间',
    `audit_time`  DATETIME               DEFAULT NULL COMMENT '审核时间',
    `auditor_id`  BIGINT                 DEFAULT NULL COMMENT '审核人',
    `remark`      VARCHAR(200)           DEFAULT NULL COMMENT '审核意见',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_score_selection` (`selection_id`),
    KEY `idx_score_status` (`status`),
    CONSTRAINT `fk_score_selection` FOREIGN KEY (`selection_id`) REFERENCES `course_selection` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';

-- ------------------------------------------------------------
-- 11. 成绩审核流水表
-- ------------------------------------------------------------
CREATE TABLE `score_audit` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `score_id`    BIGINT      NOT NULL COMMENT '成绩记录',
    `auditor_id`  BIGINT      NOT NULL COMMENT '审核人（sys_user.id）',
    `action`      VARCHAR(10) NOT NULL COMMENT 'APPROVE 通过 / REJECT 驳回',
    `remark`      VARCHAR(200)         DEFAULT NULL COMMENT '审核意见',
    `audit_time`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
    PRIMARY KEY (`id`),
    KEY `idx_audit_score` (`score_id`),
    CONSTRAINT `fk_audit_score` FOREIGN KEY (`score_id`) REFERENCES `score` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩审核流水表';
