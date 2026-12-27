USE jiaodian;

-- 为农资预定和农具租借单保存下单时的单价，避免管理员后续改价影响历史账单金额。
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'reservations' AND column_name = 'unit_price') = 0,
    'ALTER TABLE reservations ADD COLUMN unit_price DECIMAL(10,2) NOT NULL DEFAULT 0 AFTER quantity',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'rentals' AND column_name = 'unit_price') = 0,
    'ALTER TABLE rentals ADD COLUMN unit_price DECIMAL(10,2) NOT NULL DEFAULT 0 AFTER quantity',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 用当前价格回填历史账单的单价，保证迁移后记账本金额与迁移前一致。
UPDATE reservations r JOIN products p ON p.id = r.product_id
SET r.unit_price = p.price
WHERE r.unit_price = 0;

UPDATE rentals r JOIN tools t ON t.id = r.tool_id
SET r.unit_price = t.price
WHERE r.unit_price = 0;
