-- Align existing product and tool price columns with sql/init.sql.
-- DECIMAL(10,2) supports up to 99,999,999.99.
USE jiaodian;

ALTER TABLE products
    MODIFY COLUMN price DECIMAL(10,2) NOT NULL;

ALTER TABLE tools
    MODIFY COLUMN price DECIMAL(10,2) NOT NULL COMMENT '租金';
