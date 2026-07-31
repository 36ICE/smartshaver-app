-- ============================================================
-- 智能剃须刀 IoT 小程序后端 数据库初始化脚本
-- 数据库：smartshaver  |  字符集：utf8mb4  |  引擎：InnoDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS `smartshaver` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `smartshaver`;

-- ------------------------------------------------------------
-- 用户表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `openid`      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '微信 openid',
    `name`        VARCHAR(64)           DEFAULT '微信用户' COMMENT '用户名',
    `avatar`      VARCHAR(255)          DEFAULT NULL COMMENT '头像相对路径',
    `password`    VARCHAR(128)          DEFAULT '' COMMENT '密码（BCrypt）',
    `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_openid` (`openid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT ='用户表';

-- ------------------------------------------------------------
-- 剃须刀设备表
-- device_id 为设备出厂唯一编号，作为主键
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `device` (
    `device_id`        VARCHAR(64)  NOT NULL COMMENT '设备 ID（出厂唯一编号）',
    `openid`           VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '车主 openid',
    `name`             VARCHAR(64)           DEFAULT '智能剃须刀' COMMENT '设备名称',
    `type`             VARCHAR(32)  NOT NULL DEFAULT 'shaver' COMMENT '设备类型',
    `model`            VARCHAR(64)           DEFAULT NULL COMMENT '设备型号',
    `serial_number`    VARCHAR(64)           DEFAULT NULL COMMENT '序列号',
    `mac_address`      VARCHAR(64)           DEFAULT NULL COMMENT 'MAC 地址',
    `firmware_version` VARCHAR(64)           DEFAULT NULL COMMENT '固件版本',
    `hardware_version` VARCHAR(64)           DEFAULT NULL COMMENT '硬件版本',
    `battery_level`    INT                   DEFAULT NULL COMMENT '电量百分比 0-100',
    `status`           TINYINT               DEFAULT 0 COMMENT '0 离线 / 1 在线',
    `last_online_time` DATETIME              DEFAULT NULL COMMENT '最后在线时间',
    `bind_time`        DATETIME              DEFAULT NULL COMMENT '绑定时间',
    `create_time`      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`device_id`),
    KEY `idx_device_openid` (`openid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT ='剃须刀设备表';

-- ------------------------------------------------------------
-- 录音表
-- device_id 加唯一约束，强制「一设备一录音」
-- waveform 以 JSON 字符串存储
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `recording` (
    `id`          VARCHAR(64)  NOT NULL COMMENT '录音记录 ID',
    `device_id`   VARCHAR(64)  NOT NULL COMMENT '设备 ID',
    `url`         VARCHAR(255) NOT NULL COMMENT '录音文件相对路径',
    `waveform`    TEXT                  COMMENT '音波数据 JSON',
    `duration`    BIGINT                DEFAULT NULL COMMENT '录音时长（毫秒）',
    `file_size`   BIGINT                DEFAULT NULL COMMENT '文件大小（字节）',
    `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_recording_device` (`device_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT ='录音表';

-- ------------------------------------------------------------
-- 用户素材表
-- 按 openid + type 隔离：animation / image
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user_asset` (
    `id`          VARCHAR(64)  NOT NULL COMMENT '素材 ID',
    `openid`      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '用户 openid',
    `type`        VARCHAR(16)  NOT NULL DEFAULT 'image' COMMENT 'animation / image',
    `url`         VARCHAR(255) NOT NULL COMMENT '素材相对路径',
    `file_name`   VARCHAR(255)          DEFAULT NULL COMMENT '原始文件名',
    `file_size`   BIGINT                DEFAULT NULL COMMENT '文件大小（字节）',
    `create_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_asset_openid_type` (`openid`, `type`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT ='用户素材表';
