USE jiaodian;

-- 产品中心的品种明细：属于某个农产品分类，例如辣椒类下的小米辣、二荆条。
CREATE TABLE IF NOT EXISTS produce_varieties (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name        VARCHAR(50) NOT NULL,
    image       VARCHAR(255),
    description VARCHAR(1000) NOT NULL DEFAULT '',
    CONSTRAINT fk_produce_variety_category FOREIGN KEY (category_id)
        REFERENCES produce_categories(id) ON DELETE CASCADE
);

-- 为已存在且名称包含“辣椒”的分类补充示例品种。
INSERT INTO produce_varieties (category_id, name, image, description)
SELECT c.id, '小米辣', '/images/produce/xiaomi-la.jpg', '果形细小、辣味浓烈，适合鲜食与制作蘸水，成熟后由青转红。'
FROM produce_categories c
WHERE c.name LIKE '%辣椒%'
  AND NOT EXISTS (SELECT 1 FROM produce_varieties v WHERE v.category_id = c.id AND v.name = '小米辣');

INSERT INTO produce_varieties (category_id, name, image, description)
SELECT c.id, '二荆条', '/images/produce/erjingtiao.jpg', '果实细长、辣度适中、香味突出，适合鲜食、炒制与制作辣椒酱。'
FROM produce_categories c
WHERE c.name LIKE '%辣椒%'
  AND NOT EXISTS (SELECT 1 FROM produce_varieties v WHERE v.category_id = c.id AND v.name = '二荆条');

INSERT INTO produce_varieties (category_id, name, image, description)
SELECT c.id, '朝天椒', '/images/produce/chaotianjiao.jpg', '果实朝上生长、辣度较高，适合晾晒干制与加工辣椒粉。'
FROM produce_categories c
WHERE c.name LIKE '%辣椒%'
  AND NOT EXISTS (SELECT 1 FROM produce_varieties v WHERE v.category_id = c.id AND v.name = '朝天椒');
