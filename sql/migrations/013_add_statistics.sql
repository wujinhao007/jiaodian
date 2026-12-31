USE jiaodian;

-- 数据统计与经营分析模块：库存预警阈值、农产品收购流水、救助金发放流水。
-- users 表补充注册时间，用于统计本期新增农户。

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'products' AND column_name = 'stock_warning') = 0,
    'ALTER TABLE products ADD COLUMN stock_warning INT NOT NULL DEFAULT 100',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'tools' AND column_name = 'stock_warning') = 0,
    'ALTER TABLE tools ADD COLUMN stock_warning INT NOT NULL DEFAULT 5',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'users' AND column_name = 'create_time') = 0,
    'ALTER TABLE users ADD COLUMN create_time DATETIME DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 农产品收购表：合作社向农户收购农产品的流水，是农户收入与合作社支出的数据来源。
CREATE TABLE IF NOT EXISTS produce_purchase (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL,                          -- 关联农户 users.id
    variety_name  VARCHAR(64) NOT NULL,                  -- 农产品品种名称
    weight        DECIMAL(10,2) NOT NULL,                -- 收购重量（公斤）
    unit_price    DECIMAL(10,2) NOT NULL,                -- 单价（元/公斤）
    total_amount  DECIMAL(10,2) NOT NULL,                -- 收购总金额
    purchase_time DATETIME NOT NULL,                     -- 收购发生时间
    operator      VARCHAR(32) DEFAULT NULL,              -- 经办人
    remark        VARCHAR(255) DEFAULT NULL,             -- 备注
    create_time   DATETIME NOT NULL,
    update_time   DATETIME NOT NULL,
    KEY idx_produce_purchase_user (user_id),
    KEY idx_produce_purchase_time (purchase_time),
    CONSTRAINT fk_produce_purchase_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 救助金发放表：向农户发放救助金的流水，计入合作社总支出。
CREATE TABLE IF NOT EXISTS relief_fund (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,                            -- 关联农户 users.id
    amount      DECIMAL(10,2) NOT NULL,                  -- 发放金额（元）
    grant_time  DATETIME NOT NULL,                       -- 发放时间
    reason      VARCHAR(128) DEFAULT NULL,               -- 发放原因
    operator    VARCHAR(32) DEFAULT NULL,                -- 经办人
    remark      VARCHAR(255) DEFAULT NULL,               -- 备注
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    KEY idx_relief_fund_user (user_id),
    KEY idx_relief_fund_time (grant_time),
    CONSTRAINT fk_relief_fund_user FOREIGN KEY (user_id) REFERENCES users(id)
);
