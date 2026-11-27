-- =============================================
-- 用户认证系统 - 数据库初始化脚本
-- 数据库：MySQL 8.x
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS user_auth
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE user_auth;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`     VARCHAR(50)   NOT NULL COMMENT '登录名（唯一）',
    `password`     VARCHAR(100)  NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname`     VARCHAR(50)   NOT NULL COMMENT '昵称',
    `email`        VARCHAR(100)  DEFAULT NULL COMMENT '邮箱',
    `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 测试账号（密码均为 123456，BCrypt 加密后存储）
-- 登录名: test  密码: 123456
INSERT INTO `user` (`username`, `password`, `nickname`, `email`) VALUES
('test', '$2a$10$USdw5Br1D20XImYI.QThQe.mMIb8jQ5PJmHA0bXEmIY7WRjz1DopW', '测试用户', 'test@example.com');