USE jiaodian;

CREATE TABLE IF NOT EXISTS gallery_photos (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(100) NOT NULL,
    image       VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT ''
);

INSERT INTO gallery_photos (title, image, description)
SELECT '田间生机', '/images/produce/xiaomi-la.jpg', '红绿相间的辣椒在枝叶间生长。'
WHERE NOT EXISTS (
    SELECT 1 FROM gallery_photos WHERE image = '/images/produce/xiaomi-la.jpg'
);

INSERT INTO gallery_photos (title, image, description)
SELECT '丰收时节', '/images/produce/chaotianjiao.jpg', '阳光下成熟的红色辣椒。'
WHERE NOT EXISTS (
    SELECT 1 FROM gallery_photos WHERE image = '/images/produce/chaotianjiao.jpg'
);

INSERT INTO gallery_photos (title, image, description)
SELECT '绿色种植', '/images/produce/erjingtiao.jpg', '枝头挂满青绿色辣椒。'
WHERE NOT EXISTS (
    SELECT 1 FROM gallery_photos WHERE image = '/images/produce/erjingtiao.jpg'
);
