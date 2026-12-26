-- ============================================================
-- 校园二手书交易平台 · 数据库结构
-- MySQL 8.0+ / InnoDB / utf8mb4 / utf8mb4_general_ci
-- 使用：mysql -uroot -p --default-character-set=utf8mb4 < schema.sql
-- 注意：脚本会重建 4 张业务表，请先备份已有数据。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `book_market`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE `book_market`;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `book`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户表：密码字段只保存 BCrypt 哈希
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户 id',
    `username` VARCHAR(30) NOT NULL COMMENT '登录名',
    `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
    `nickname` VARCHAR(30) NOT NULL COMMENT '昵称',
    `phone` VARCHAR(20) NULL COMMENT '手机号（选填）',
    `role` VARCHAR(10) NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 正常 / 0 禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    CONSTRAINT `chk_user_role` CHECK (`role` IN ('USER', 'ADMIN')),
    CONSTRAINT `chk_user_status` CHECK (`status` IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表';

-- 分类表：enabled 用于落实“发布时必须是存在且启用的分类”
CREATE TABLE `category` (
    `id` INT NOT NULL AUTO_INCREMENT COMMENT '分类 id',
    `name` VARCHAR(30) NOT NULL COMMENT '分类名称',
    `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 停用',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_name` (`name`),
    CONSTRAINT `chk_category_enabled` CHECK (`enabled` IN (0, 1))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '二手书分类表';

-- 二手书表：cover_path 只保存 WAR 之外上传目录中的相对文件名
CREATE TABLE `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '二手书 id',
    `title` VARCHAR(80) NOT NULL COMMENT '书名',
    `category_id` INT NOT NULL COMMENT '分类 id',
    `seller_id` BIGINT NOT NULL COMMENT '发布者 id',
    `price` DECIMAL(10, 2) NOT NULL COMMENT '价格',
    `condition_level` VARCHAR(20) NOT NULL COMMENT '品相',
    `description` TEXT NOT NULL COMMENT '描述',
    `cover_path` VARCHAR(255) NOT NULL COMMENT '封面相对文件名',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE / OFF_SHELF / DELETED',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`),
    KEY `idx_book_category` (`category_id`),
    KEY `idx_book_seller` (`seller_id`),
    KEY `idx_book_status_time` (`status`, `create_time`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_book_seller` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `chk_book_price` CHECK (`price` > 0),
    CONSTRAINT `chk_book_condition` CHECK (`condition_level` IN ('全新', '九成新', '八成新', '七成新', '有笔记')),
    CONSTRAINT `chk_book_status` CHECK (`status` IN ('ON_SALE', 'OFF_SHELF', 'DELETED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '二手书表';

-- 留言表：关联二手书与留言用户
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '留言 id',
    `book_id` BIGINT NOT NULL COMMENT '二手书 id',
    `user_id` BIGINT NOT NULL COMMENT '留言用户 id',
    `content` VARCHAR(500) NOT NULL COMMENT '留言内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
    PRIMARY KEY (`id`),
    KEY `idx_message_book_time` (`book_id`, `create_time`),
    KEY `idx_message_user` (`user_id`),
    CONSTRAINT `fk_message_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '二手书留言表';
