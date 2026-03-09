CREATE TABLE IF NOT EXISTS rules (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     device_id VARCHAR(64) NOT NULL UNIQUE,
    upper_ratio DOUBLE NOT NULL DEFAULT 0.5,
    min_area INT NOT NULL DEFAULT 5000,
    min_aspect_ratio DOUBLE NOT NULL DEFAULT 0.8,
    max_aspect_ratio DOUBLE NOT NULL DEFAULT 3.0,
    min_count_10s INT NOT NULL DEFAULT 3,
    min_count_60s INT NOT NULL DEFAULT 8,
    max_position_var DOUBLE NOT NULL DEFAULT 500.0,
    dedup_time_sec INT NOT NULL DEFAULT 20,
    dedup_distance_px DOUBLE NOT NULL DEFAULT 150.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );


CREATE TABLE IF NOT EXISTS mating_events_effective (
                                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                       raw_event_id BIGINT NOT NULL,
                                                       device_id VARCHAR(64) NOT NULL,
    ts TIMESTAMP NOT NULL,
    reason VARCHAR(64) NOT NULL,
    screenshot_url VARCHAR(512),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_effective_device_ts (device_id, ts),
    CONSTRAINT fk_effective_raw FOREIGN KEY (raw_event_id)
    REFERENCES mating_events_raw (id)
    );
CREATE TABLE IF NOT EXISTS devices (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id   VARCHAR(64) NOT NULL UNIQUE,
    name        VARCHAR(128),
    model       VARCHAR(128),
    location    VARCHAR(255),
    remark      VARCHAR(255),
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS farm_site (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(128) NOT NULL,
    location    VARCHAR(255),
    remark      VARCHAR(255),
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );
ALTER TABLE devices
    ADD COLUMN site_id BIGINT NULL;

-- V3__split_raw_hot_and_archive.sql

-- 1. 热表（线上用）
CREATE TABLE IF NOT EXISTS mating_events_raw_hot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(64) NOT NULL,
    video_id  VARCHAR(64),
    frame_index BIGINT NOT NULL,
    ts DATETIME NOT NULL,
    bbox_x1 DOUBLE,
    bbox_y1 DOUBLE,
    bbox_x2 DOUBLE,
    bbox_y2 DOUBLE,
    center_x DOUBLE,
    center_y DOUBLE,
    img_w INT,
    img_h INT,
    yolo_conf DOUBLE,
    contrastive_prob DOUBLE,
    model_yolo VARCHAR(64),
    model_contrastive VARCHAR(64),
    model_version VARCHAR(64),
    screenshot_url VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_device_frame (device_id, frame_index),
    KEY idx_device_ts (device_id, ts)
    );

-- 2. 归档表（结构保持一致，但是可以少一些索引）
CREATE TABLE IF NOT EXISTS mating_events_raw_archive LIKE mating_events_raw_hot;
-- 可以手动删掉不必要的索引，保留 ts 或 device_id + ts 即可

