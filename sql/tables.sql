CREATE DATABASE IF NOT EXISTS demo CHARACTER SET = 'utf8mb4' COLLATE = 'utf8mb4_unicode_ci';

use demo;

-- account --
CREATE TABLE account (
     account_id      BIGINT UNSIGNED NOT NULL COMMENT '账户ID，系统内部唯一',
     user_id         VARCHAR(64) NOT NULL COMMENT '用户ID标识',
     password_hash   VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
     password_salt   VARBINARY(32) NULL COMMENT '若使用 Argon2, PBKDF2 则必需',
     user_type       VARCHAR(16) NOT NULL COMMENT '用户标识类型: email/phone/google/apple',
     `currency`       VARCHAR(3) NOT NULL COMMENT '币种（如 CNY、USD）',
     balance         BIGINT NOT NULL DEFAULT 0 COMMENT '可用余额，单位为最小货币单位（如分）',
     `status`        TINYINT NOT NULL DEFAULT 1 COMMENT '账户状态：1正常，2冻结，3关闭',
     created_at      BIGINT NOT NULL COMMENT '创建时间, UTC ms',
     updated_at      BIGINT NOT NULL COMMENT '更新时间, UTC ms',

     PRIMARY KEY (account_id),
     UNIQUE KEY uk_user_currency (user_id, `currency`),
     KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户表(多币种)';

-- transaction --
CREATE TABLE transaction (
     transaction_id VARCHAR(32) NOT NULL COMMENT '流水号',
     business_id VARBINARY(16) NOT NULL COMMENT '幂等键',
     from_account_id BIGINT UNSIGNED NOT NULL COMMENT '转出方',
     to_account_id BIGINT UNSIGNED NOT NULL COMMENT '转入方',
     amount BIGINT NOT NULL COMMENT '金额, 单位为最小货币单位（如分）',
     `status` VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT '状态 - pending, success, failed',
     after_balance BIGINT NOT NULL COMMENT '操作后余额',
     initiated_at BIGINT NOT NULL COMMENT '用户发起转账时间(UTC 毫秒时间戳)',
     created_at BIGINT NOT NULL COMMENT '记录入库时间(UTC 毫秒时间戳)',
     finished_at BIGINT COMMENT '交易完成时间(UTC 毫秒时间戳)',

     PRIMARY KEY (transaction_id),
     UNIQUE KEY uk_business_id (business_id),
     UNIQUE KEY idx_from_user_id_request_time (from_account_id, initiated_at),
     KEY idx_to_user_id_request_time (to_account_id, initiated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易流水表';



CREATE TABLE event (
    event_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1=未开始, 2=进行中, 3=结束',
    start_time TIMESTAMP COMMENT 'Event 开始时间',
    end_time TIMESTAMP COMMENT 'Event 截至时间',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE event_option (
    option_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    option_text VARCHAR(255) NOT NULL,
    display_order INT DEFAULT 0,
    is_active TINYINT DEFAULT 1 COMMENT '1=有效,0=禁用',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_event_id (event_id)
) ENGINE=InnoDB;

CREATE TABLE event_vote_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    option_id BIGINT NOT NULL,
    user_id BIGINT DEFAULT NULL,   -- 匿名投票可为空
    amount INT DEFAULT 1 COMMENT '投票的权重，1=普通投票',

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_event_id (event_id),
    INDEX idx_user_event (user_id, event_id)
) ENGINE=InnoDB;