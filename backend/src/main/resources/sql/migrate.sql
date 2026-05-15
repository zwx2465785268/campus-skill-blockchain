-- 数据库增量升级脚本
-- 如果已经有数据在跑，执行此 SQL 无需重新 init

USE campus_skill;

ALTER TABLE `user`
    ADD COLUMN `teacher_id` VARCHAR(64) DEFAULT NULL COMMENT '所属教师ID（仅学生角色使用）' AFTER `role`,
    ADD INDEX `idx_teacher_id` (`teacher_id`);

INSERT IGNORE INTO `user` (`user_id`, `username`, `password`, `role`) VALUES
('5', 'reviewer1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPh7n5ZzxIG2qOvW', '校级审核员');

ALTER TABLE `skill`
    ADD COLUMN `image_url` VARCHAR(500) DEFAULT NULL COMMENT '上传的证书图片路径' AFTER `certificate_url`,
    ADD COLUMN `teacher_verify_date` DATETIME DEFAULT NULL COMMENT '教师审核时间' AFTER `reject_reason`,
    ADD COLUMN `school_reviewer_id` VARCHAR(64) DEFAULT NULL COMMENT '校级审核人ID' AFTER `teacher_verify_date`,
    ADD COLUMN `school_reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '校级拒绝原因' AFTER `school_reviewer_id`,
    ADD COLUMN `school_verify_date` DATETIME DEFAULT NULL COMMENT '校级审核时间' AFTER `school_reject_reason`,
    ADD COLUMN `tx_id` VARCHAR(100) DEFAULT NULL COMMENT '链上交易ID' AFTER `school_verify_date`,
    MODIFY COLUMN `status` VARCHAR(20) NOT NULL DEFAULT '待审核' COMMENT '审核状态（待审核/教师已通过/已审核/拒绝/校级拒绝）',
    MODIFY COLUMN `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '教师拒绝原因',
    ADD INDEX `idx_teacher_id` (`teacher_id`);
