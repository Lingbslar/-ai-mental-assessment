-- ============================================
-- AI 心理评估系统 — 数据库建表脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS mental_health
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE mental_health;

-- 1. 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `student_no` VARCHAR(20) DEFAULT NULL,
    `real_name` VARCHAR(20) DEFAULT NULL,
    `gender` TINYINT DEFAULT 0 COMMENT '0女 1男',
    `college` VARCHAR(50) DEFAULT NULL,
    `grade` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0学生 1管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 量表表
DROP TABLE IF EXISTS `scale`;
CREATE TABLE `scale` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `instruction` TEXT COMMENT '指导语',
    `question_count` INT NOT NULL DEFAULT 0,
    `dimension_count` INT NOT NULL DEFAULT 0,
    `estimated_time` INT DEFAULT 10 COMMENT '预计耗时(分钟)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 维度表
DROP TABLE IF EXISTS `dimension`;
CREATE TABLE `dimension` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `scale_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `sort_order` INT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_scale_id` (`scale_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 题目表
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `scale_id` BIGINT NOT NULL,
    `dimension_id` BIGINT NOT NULL,
    `content` VARCHAR(500) NOT NULL,
    `sort_order` INT DEFAULT 0,
    `options` VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_scale_id` (`scale_id`),
    KEY `idx_dimension_id` (`dimension_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 测评记录表
DROP TABLE IF EXISTS `scale_record`;
CREATE TABLE `scale_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `scale_id` BIGINT NOT NULL,
    `total_score` DECIMAL(6,2) DEFAULT 0,
    `level` TINYINT DEFAULT 0 COMMENT '0正常 1轻度 2中度 3重度',
    `dimension_scores` JSON,
    `answers` JSON,
    `ai_interpretation` JSON COMMENT 'AI解读结果',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_scale` (`user_id`, `scale_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 日记表
DROP TABLE IF EXISTS `diary`;
CREATE TABLE `diary` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `type` VARCHAR(20) NOT NULL DEFAULT 'text' COMMENT 'text/voice/drawing/selfie',
    `title` VARCHAR(200) DEFAULT NULL,
    `content` TEXT,
    `media_url` VARCHAR(500) DEFAULT NULL COMMENT '语音/图片/绘画URL',
    `sentiment` VARCHAR(10) DEFAULT NULL COMMENT 'positive/neutral/negative',
    `sentiment_score` DECIMAL(4,3) DEFAULT NULL,
    `emotion_type` VARCHAR(20) DEFAULT NULL,
    `keywords` JSON,
    `ai_analysis` JSON COMMENT 'AI分析完整结果JSON',
    `suggestion` TEXT,
    `is_public` TINYINT DEFAULT 0 COMMENT '0私密 1公开',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. AI 对话记录表
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `session_id` VARCHAR(50) NOT NULL COMMENT '对话会话ID',
    `role` VARCHAR(10) NOT NULL COMMENT 'user/assistant',
    `content` TEXT NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_session` (`user_id`, `session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 冥想记录表
DROP TABLE IF EXISTS `meditation`;
CREATE TABLE `meditation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `mood_before` VARCHAR(20) DEFAULT NULL,
    `duration` INT DEFAULT 5 COMMENT '时长(分钟)',
    `script` TEXT COMMENT 'AI生成的引导词',
    `theme` VARCHAR(50) DEFAULT NULL,
    `completed` TINYINT DEFAULT 0 COMMENT '0未完成 1已完成',
    `mood_after` VARCHAR(20) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. 音乐推荐记录表
DROP TABLE IF EXISTS `music_recommend`;
CREATE TABLE `music_recommend` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `mood` VARCHAR(20) DEFAULT NULL,
    `sentiment` VARCHAR(10) DEFAULT NULL,
    `recommendations` JSON COMMENT '推荐歌曲列表',
    `playlist_theme` VARCHAR(100) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. 预警表
DROP TABLE IF EXISTS `alert`;
CREATE TABLE `alert` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `source_type` VARCHAR(20) NOT NULL COMMENT 'scale/diary/drawing/chat',
    `source_id` BIGINT DEFAULT NULL,
    `risk_level` TINYINT NOT NULL DEFAULT 1 COMMENT '1低 2中 3高',
    `reason` VARCHAR(500) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理 2已忽略',
    `handler_id` BIGINT DEFAULT NULL,
    `handle_note` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. 系统配置表
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `config_key` VARCHAR(50) NOT NULL UNIQUE,
    `config_value` VARCHAR(500) NOT NULL,
    `description` VARCHAR(200) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
