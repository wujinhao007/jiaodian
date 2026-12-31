-- ============================================
-- 纳雍县八零版种养殖农民专业合作社 —— 农业合作社线上平台 数据库初始化脚本
-- 执行方式：mysql -u root -p < init.sql
-- 已存在的旧数据库升级时，请按 README.md 中列出的顺序执行 sql/migrations/。
-- ============================================

CREATE DATABASE IF NOT EXISTS jiaodian CHARACTER SET utf8mb4;
USE jiaodian;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,     -- 登录账号
    password VARCHAR(100) NOT NULL,           -- BCrypt 哈希后的密码
    role     VARCHAR(20) NOT NULL,            -- FARMER（农户）/ ADMIN（管理员）
    name     VARCHAR(50) DEFAULT NULL,        -- 姓名（注册后可在个人资料中补充）
    phone    VARCHAR(20),
    address  VARCHAR(255),
    leader   VARCHAR(50),
    create_time DATETIME DEFAULT NULL         -- 注册时间，用于统计新增农户
);

-- 2. 农资表（商品）
CREATE TABLE IF NOT EXISTS products (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    category    VARCHAR(10) NOT NULL,
    image       VARCHAR(255),
    unit        VARCHAR(10) NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    description TEXT,
    stock         INT NOT NULL DEFAULT 0,      -- 可预定库存
    stock_warning INT NOT NULL DEFAULT 100     -- 库存预警阈值
);

-- 2.1 产品中心品类
CREATE TABLE IF NOT EXISTS produce_categories (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    slug        VARCHAR(60) NOT NULL UNIQUE,
    name        VARCHAR(50) NOT NULL,
    image       VARCHAR(255),
    description VARCHAR(2000) NOT NULL DEFAULT ''
);

-- 2.2 产品中心品种明细
CREATE TABLE IF NOT EXISTS produce_varieties (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name        VARCHAR(50) NOT NULL,
    image       VARCHAR(255),
    description VARCHAR(1000) NOT NULL DEFAULT '',
    CONSTRAINT fk_produce_variety_category FOREIGN KEY (category_id)
        REFERENCES produce_categories(id) ON DELETE CASCADE
);

-- 2.3 合作社精美图集
CREATE TABLE IF NOT EXISTS gallery_photos (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    image       VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    video       VARCHAR(255) DEFAULT NULL
);

-- 3. 农资预定单表
CREATE TABLE IF NOT EXISTS reservations (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10,2) NOT NULL DEFAULT 0,        -- 下单时的单价快照
    create_time DATETIME NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING/APPROVED/REJECTED
    reviewer_id INT DEFAULT NULL,
    review_comment VARCHAR(500) DEFAULT NULL,
    review_time DATETIME DEFAULT NULL,
    completed   TINYINT(1) NOT NULL DEFAULT 0,          -- 管理员是否标记为已完成
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 4. 农具表
CREATE TABLE IF NOT EXISTS tools (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL,
    image       VARCHAR(255),
    unit        VARCHAR(10) NOT NULL,
    price       DECIMAL(10,2) NOT NULL,       -- 租金
    description TEXT,
    stock         INT NOT NULL DEFAULT 0,      -- 剩余数量
    stock_warning INT NOT NULL DEFAULT 5       -- 库存预警阈值
);

-- 5. 农具租借单表
CREATE TABLE IF NOT EXISTS rentals (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    tool_id     INT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10,2) NOT NULL DEFAULT 0,             -- 下单时的租金单价快照
    start_time  DATETIME NOT NULL,             -- 借出时间
    end_time    DATETIME NOT NULL,             -- 归还时间
    create_time DATETIME NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reviewer_id INT DEFAULT NULL,
    review_comment VARCHAR(500) DEFAULT NULL,
    review_time DATETIME DEFAULT NULL,
    completed   TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (tool_id) REFERENCES tools(id)
);

-- 6. 消息通知表
CREATE TABLE IF NOT EXISTS notifications (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    content     TEXT NOT NULL,
    category    VARCHAR(20) NOT NULL DEFAULT 'COMPANY',
    link        VARCHAR(255),
    video       VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL
);

-- 7. 账目表（已建未启用，功能扩展预留）
CREATE TABLE IF NOT EXISTS accounts (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    type        VARCHAR(10) NOT NULL,          -- 收入/支出
    amount      DECIMAL(10,2) NOT NULL,
    remark      VARCHAR(255),
    create_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 8. 价格记录表（已建未启用，价格追溯预留）
CREATE TABLE IF NOT EXISTS price_records (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    product_id  INT NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    create_time DATETIME NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 9. 收购收入记录表（记账本的收入来源）
CREATE TABLE IF NOT EXISTS purchase_records (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       INT NOT NULL,
    crop_name     VARCHAR(50) NOT NULL,                 -- 农作物名称，例如小米辣
    quantity      DECIMAL(10,2) NOT NULL,               -- 收购数量
    unit          VARCHAR(10) NOT NULL DEFAULT '千克',   -- 计量单位
    amount        DECIMAL(10,2) NOT NULL,               -- 收购所得金额（元）
    purchase_time DATETIME NOT NULL,                    -- 收购时间
    remark        VARCHAR(255) DEFAULT NULL,            -- 备注
    create_time   DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 10. 备忘录表（个人中心的常用工具）
CREATE TABLE IF NOT EXISTS memos (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    content     VARCHAR(1000) NOT NULL,                 -- 备忘内容
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 11. 农产品收购表（合作社向农户收购的流水，农户收入与合作社支出的数据来源）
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

-- 12. 救助金发放表（向农户发放救助金的流水，计入合作社总支出）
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

-- ============ 测试数据 ============

INSERT INTO products (name, category, unit, price, stock, description) VALUES
('复合肥', '化肥', '袋', 128.00, 100, '高浓度复合肥，适合辣椒基肥'),
('尿素', '化肥', '袋', 98.50, 200, '氮肥，追肥用'),
('辣椒种子', '种子', '包', 15.00, 500, '高辣度朝天椒种子'),
('敌敌畏', '农药', '瓶', 22.00, 300, '广谱杀虫剂');

INSERT INTO tools (name, unit, price, stock, description) VALUES
('拖拉机', '台', 200.00, 3, '大型耕地拖拉机'),
('喷雾器', '台', 30.00, 10, '农药喷洒喷雾器'),
('收割机', '台', 500.00, 2, '辣椒收割机');

INSERT INTO gallery_photos (title, image, description) VALUES
('田间生机', '/images/produce/xiaomi-la.jpg', '红绿相间的辣椒在枝叶间生长。'),
('丰收时节', '/images/produce/chaotianjiao.jpg', '阳光下成熟的红色辣椒。'),
('绿色种植', '/images/produce/erjingtiao.jpg', '枝头挂满青绿色辣椒。');

-- 用户数据说明：密码经 BCrypt 哈希，无法在脚本中直接预置。
-- 请在系统注册页注册账号；如需管理员，注册后执行：
--   UPDATE users SET role = 'ADMIN' WHERE username = '你的账号';
