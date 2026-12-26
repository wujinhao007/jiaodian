-- Add categories to existing notifications and treat legacy entries as company notices.
USE jiaodian;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'notifications' AND column_name = 'category') = 0,
    'ALTER TABLE notifications ADD COLUMN category VARCHAR(20) NOT NULL DEFAULT ''COMPANY'' AFTER content',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
