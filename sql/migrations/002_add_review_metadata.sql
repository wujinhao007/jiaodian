-- Add review details without replacing existing application records.
USE jiaodian;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'reservations' AND column_name = 'reviewer_id') = 0,
    'ALTER TABLE reservations ADD COLUMN reviewer_id INT DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'reservations' AND column_name = 'review_comment') = 0,
    'ALTER TABLE reservations ADD COLUMN review_comment VARCHAR(500) DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'reservations' AND column_name = 'review_time') = 0,
    'ALTER TABLE reservations ADD COLUMN review_time DATETIME DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'rentals' AND column_name = 'reviewer_id') = 0,
    'ALTER TABLE rentals ADD COLUMN reviewer_id INT DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'rentals' AND column_name = 'review_comment') = 0,
    'ALTER TABLE rentals ADD COLUMN review_comment VARCHAR(500) DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'rentals' AND column_name = 'review_time') = 0,
    'ALTER TABLE rentals ADD COLUMN review_time DATETIME DEFAULT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
