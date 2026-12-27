USE jiaodian;

-- 记账本的收购收入记录：农户农作物被合作社收购的品种、数量、金额与收购时间。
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
    CONSTRAINT fk_purchase_record_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 备忘录：用户随手记录的待办和提醒，仅本人可见可改。
CREATE TABLE IF NOT EXISTS memos (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT NOT NULL,
    content     VARCHAR(1000) NOT NULL,                 -- 备忘内容
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    CONSTRAINT fk_memo_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
