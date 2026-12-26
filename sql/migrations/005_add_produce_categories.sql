USE jiaodian;

CREATE TABLE IF NOT EXISTS produce_categories (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    slug        VARCHAR(60) NOT NULL UNIQUE,
    name        VARCHAR(50) NOT NULL,
    image       VARCHAR(255),
    description VARCHAR(2000) NOT NULL DEFAULT ''
);

INSERT INTO produce_categories (slug, name, image, description)
SELECT 'xiaomi-la', '小米辣', '/images/produce/xiaomi-la.jpg',
       '小米辣品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。'
WHERE NOT EXISTS (SELECT 1 FROM produce_categories WHERE slug = 'xiaomi-la');

INSERT INTO produce_categories (slug, name, image, description)
SELECT 'chaotianjiao', '朝天椒', '/images/produce/chaotianjiao.jpg',
       '朝天椒品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。'
WHERE NOT EXISTS (SELECT 1 FROM produce_categories WHERE slug = 'chaotianjiao');

INSERT INTO produce_categories (slug, name, image, description)
SELECT 'erjingtiao', '二荆条', '/images/produce/erjingtiao.jpg',
       '二荆条品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。'
WHERE NOT EXISTS (SELECT 1 FROM produce_categories WHERE slug = 'erjingtiao');
