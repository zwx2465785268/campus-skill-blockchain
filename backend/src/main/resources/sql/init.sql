CREATE DATABASE IF NOT EXISTS campus_skill DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_skill;

DROP TABLE IF EXISTS `credit`;
DROP TABLE IF EXISTS `job_record`;
DROP TABLE IF EXISTS `skill`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户唯一ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `role` VARCHAR(20) NOT NULL COMMENT '用户角色（学生/老师/企业/管理员）',
    `teacher_id` VARCHAR(64) DEFAULT NULL COMMENT '所属教师ID（仅学生角色使用）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `skill` (
    `skill_id` VARCHAR(64) NOT NULL COMMENT '技能唯一ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '学生ID',
    `skill_name` VARCHAR(100) NOT NULL COMMENT '技能名称',
    `description` TEXT COMMENT '技能描述',
    `certificate_url` VARCHAR(500) COMMENT '证书链接',
    `image_url` VARCHAR(500) COMMENT '上传的证书图片路径',
    `status` VARCHAR(20) NOT NULL DEFAULT '待审核' COMMENT '审核状态（待审核/教师已通过/已审核/拒绝/校级拒绝）',
    `teacher_id` VARCHAR(64) COMMENT '审核教师ID',
    `reject_reason` VARCHAR(500) COMMENT '教师拒绝原因',
    `teacher_verify_date` DATETIME COMMENT '教师审核时间',
    `school_reviewer_id` VARCHAR(64) COMMENT '校级审核人ID',
    `school_reject_reason` VARCHAR(500) COMMENT '校级拒绝原因',
    `school_verify_date` DATETIME COMMENT '校级审核时间',
    `tx_id` VARCHAR(100) COMMENT '链上交易ID',
    `submission_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `verify_date` DATETIME COMMENT '最终审核时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`skill_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能表';

CREATE TABLE `job_record` (
    `job_id` VARCHAR(64) NOT NULL COMMENT '兼职记录ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '学生ID',
    `company_id` VARCHAR(64) NOT NULL COMMENT '企业ID',
    `company` VARCHAR(100) NOT NULL COMMENT '企业名称',
    `job_title` VARCHAR(100) COMMENT '兼职标题',
    `job_info` TEXT COMMENT '工作描述',
    `evaluation_score` INT DEFAULT NULL COMMENT '企业评分',
    `evaluation_comment` VARCHAR(500) COMMENT '评价内容',
    `status` VARCHAR(20) NOT NULL DEFAULT '进行中' COMMENT '状态',
    `tx_id` VARCHAR(100) COMMENT '链上交易ID',
    `apply_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `completion_date` DATETIME COMMENT '完成时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`job_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_company_id` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兼职记录表';

CREATE TABLE `credit` (
    `credit_id` VARCHAR(64) NOT NULL COMMENT '信用评分记录ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '学生ID',
    `credit_score` INT NOT NULL DEFAULT 70 COMMENT '学生信用分（0-100）',
    `tx_id` VARCHAR(100) COMMENT '链上交易ID',
    `last_update` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`credit_id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用评分表';

INSERT INTO `user` (`user_id`, `username`, `password`, `role`) VALUES
('1', 'admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPh7n5ZzxIG2qOvW', '管理员'),
('2', 'teacher1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPh7n5ZzxIG2qOvW', '老师'),
('3', 'company1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPh7n5ZzxIG2qOvW', '企业'),
('4', 'student1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPh7n5ZzxIG2qOvW', '学生');
