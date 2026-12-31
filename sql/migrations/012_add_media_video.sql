USE jiaodian;

-- 为合作社通知/行业新闻与精美图集增加视频字段，支持管理员在发布内容时上传视频。
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'notifications' AND column_name = 'video') = 0,
    'ALTER TABLE notifications ADD COLUMN video VARCHAR(255) DEFAULT NULL AFTER link',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'gallery_photos' AND column_name = 'video') = 0,
    'ALTER TABLE gallery_photos ADD COLUMN video VARCHAR(255) DEFAULT NULL AFTER description',
    'SELECT 1'
);
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
