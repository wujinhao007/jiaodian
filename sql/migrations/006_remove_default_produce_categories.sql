USE jiaodian;

DELETE FROM produce_categories
WHERE (slug = 'xiaomi-la'
       AND name = '小米辣'
       AND image = '/images/produce/xiaomi-la.jpg'
       AND description = '小米辣品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。')
   OR (slug = 'chaotianjiao'
       AND name = '朝天椒'
       AND image = '/images/produce/chaotianjiao.jpg'
       AND description = '朝天椒品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。')
   OR (slug = 'erjingtiao'
       AND name = '二荆条'
       AND image = '/images/produce/erjingtiao.jpg'
       AND description = '二荆条品类展示。具体规格、供货与销售安排以合作社后续发布的信息为准。');
