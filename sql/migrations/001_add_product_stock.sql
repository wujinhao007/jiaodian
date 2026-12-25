-- Run against an existing jiaodian database before deploying code that uses products.stock.
-- New installations get this column from sql/init.sql.
USE jiaodian;

SET @stock_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'products'
      AND column_name = 'stock'
);

SET @stock_migration_sql = IF(
    @stock_column_exists = 0,
    'ALTER TABLE products ADD COLUMN stock INT NOT NULL DEFAULT 0 COMMENT ''可预定库存''',
    'SELECT ''products.stock already exists'''
);

PREPARE stock_migration FROM @stock_migration_sql;
EXECUTE stock_migration;
DEALLOCATE PREPARE stock_migration;

-- Existing databases start at zero because historical physical stock cannot be inferred.
-- Set accurate available stock (after existing PENDING/APPROVED reservations) before accepting new reservations.
