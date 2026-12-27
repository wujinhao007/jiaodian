# 04 · 数据库设计、关系与迁移

[返回 Wiki 首页](README.md) · 主脚本：[sql/init.sql](../../sql/init.sql)

## 1. 数据库概况

- 默认数据库：`jiaodian`。
- 字符集：`utf8mb4`。
- 初始化入口：[init.sql](../../sql/init.sql)。
- 旧库升级目录：[sql/migrations](../../sql/migrations)。
- 数据访问：MyBatis-Plus 通用 CRUD + Mapper 注解 SQL。
- 当前共 10 张表，其中 8 张有实体或直接业务查询，`accounts` 完全预留，`price_records` 仅有计数查询。

## 2. 表关系图

```mermaid
erDiagram
    USERS ||--o{ RESERVATIONS : "user_id"
    PRODUCTS ||--o{ RESERVATIONS : "product_id"
    USERS ||--o{ RENTALS : "user_id"
    TOOLS ||--o{ RENTALS : "tool_id"
    USERS ||--o{ ACCOUNTS : "user_id（预留）"
    PRODUCTS ||--o{ PRICE_RECORDS : "product_id（预留）"

    USERS {
        INT id PK
        VARCHAR username UK
        VARCHAR password
        VARCHAR role
        VARCHAR name
        VARCHAR phone
        VARCHAR address
        VARCHAR leader
    }
    PRODUCTS {
        INT id PK
        VARCHAR name
        VARCHAR category
        VARCHAR image
        VARCHAR unit
        DECIMAL price
        TEXT description
        INT stock
    }
    RESERVATIONS {
        INT id PK
        INT user_id FK
        INT product_id FK
        INT quantity
        DATETIME create_time
        VARCHAR status
        INT reviewer_id
        VARCHAR review_comment
        DATETIME review_time
    }
    TOOLS {
        INT id PK
        VARCHAR name
        VARCHAR image
        VARCHAR unit
        DECIMAL price
        TEXT description
        INT stock
    }
    RENTALS {
        INT id PK
        INT user_id FK
        INT tool_id FK
        INT quantity
        DATETIME start_time
        DATETIME end_time
        DATETIME create_time
        VARCHAR status
        INT reviewer_id
        VARCHAR review_comment
        DATETIME review_time
    }
    PRODUCE_CATEGORIES {
        BIGINT id PK
        VARCHAR slug UK
        VARCHAR name
        VARCHAR image
        VARCHAR description
    }
    GALLERY_PHOTOS {
        BIGINT id PK
        VARCHAR title
        VARCHAR image
        VARCHAR description
    }
    NOTIFICATIONS {
        INT id PK
        VARCHAR title
        TEXT content
        VARCHAR category
        VARCHAR link
        DATETIME create_time
    }
```

`reviewer_id` 在逻辑上指向 `users.id`，但 SQL 没有为它声明外键。`produce_categories`、`gallery_photos`、`notifications` 是独立内容表，不与其他表建立外键。

## 3. 数据表字典

### 3.1 users · 用户表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 用户 ID；Java 实体使用 Long |
| `username` | VARCHAR(50) NOT NULL UNIQUE | 登录账号；注册时 trim |
| `password` | VARCHAR(100) NOT NULL | BCrypt 哈希，接口响应不输出 |
| `role` | VARCHAR(20) NOT NULL | `FARMER` 或 `ADMIN`；注册固定 FARMER |
| `name` | VARCHAR(50) NULL | 显示姓名；联表缺失时部分 VO 显示“未知” |
| `phone` | VARCHAR(20) NULL | 联系电话 |
| `address` | VARCHAR(255) NULL | 联系地址 |
| `leader` | VARCHAR(50) NULL | 负责人/组长字段，当前业务接口未维护 |

### 3.2 products · 农资表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 农资 ID |
| `name` | VARCHAR(50) NOT NULL | 名称 |
| `category` | VARCHAR(10) NOT NULL | 农资分类，如化肥、种子、农药；与农产品分类表无关 |
| `image` | VARCHAR(255) NULL | HTTP(S) 或站内图片地址 |
| `unit` | VARCHAR(10) NOT NULL | 袋、包、瓶等计量单位 |
| `price` | DECIMAL(10,2) NOT NULL | 单价，最大 99,999,999.99 |
| `description` | TEXT NULL | 描述，DTO 限制 2000 字符 |
| `stock` | INT NOT NULL DEFAULT 0 | 当前可预定库存；PENDING 也会暂占 |

库存变化只发生在预定创建（减）与拒绝审核（加）；管理员资料编辑不会修改它。

### 3.3 reservations · 农资预定表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 预定单 ID |
| `user_id` | INT NOT NULL FK → users.id | 申请用户 |
| `product_id` | INT NOT NULL FK → products.id | 目标农资 |
| `quantity` | INT NOT NULL | 数量；应用层要求 > 0，数据库无 CHECK |
| `create_time` | DATETIME NOT NULL | 申请时间，由服务端生成 |
| `status` | VARCHAR(20) NOT NULL DEFAULT PENDING | PENDING / APPROVED / REJECTED |
| `reviewer_id` | INT NULL | 审核管理员 ID，逻辑关联 users.id，无外键 |
| `review_comment` | VARCHAR(500) NULL | 审核意见；拒绝时应用层要求非空 |
| `review_time` | DATETIME NULL | 审核时间 |

只有状态 PENDING 可以被审核；没有取消、领取或完成状态。

### 3.4 tools · 农具表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 农具 ID |
| `name` | VARCHAR(50) NOT NULL | 名称 |
| `image` | VARCHAR(255) NULL | 图片地址 |
| `unit` | VARCHAR(10) NOT NULL | 台等单位 |
| `price` | DECIMAL(10,2) NOT NULL | 租金；现有模型没有按天/小时分别计价 |
| `description` | TEXT NULL | 描述 |
| `stock` | INT NOT NULL DEFAULT 0 | 同一时段可分配的总数量，由管理员直接维护 |

### 3.5 rentals · 农具租借表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 租借单 ID |
| `user_id` | INT NOT NULL FK → users.id | 申请用户 |
| `tool_id` | INT NOT NULL FK → tools.id | 目标农具 |
| `quantity` | INT NOT NULL | 租借数量，应用层要求 > 0 |
| `start_time` | DATETIME NOT NULL | 借出时间 |
| `end_time` | DATETIME NOT NULL | 计划归还时间，应用层要求晚于开始时间 |
| `create_time` | DATETIME NOT NULL | 申请时间 |
| `status` | VARCHAR(20) NOT NULL DEFAULT PENDING | PENDING / APPROVED / REJECTED |
| `reviewer_id` | INT NULL | 审核管理员 ID，无外键 |
| `review_comment` | VARCHAR(500) NULL | 审核意见，拒绝时必填 |
| `review_time` | DATETIME NULL | 审核时间 |

PENDING 与 APPROVED 都参与重叠时段库存汇总，REJECTED 不参与。

### 3.6 notifications · 新闻通知表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 新闻 ID |
| `title` | VARCHAR(100) NOT NULL | 标题；DTO 当前只校验非空，未显式限制 100 |
| `content` | TEXT NOT NULL | 纯文本 + Markdown 图片/链接子集 |
| `category` | VARCHAR(20) NOT NULL DEFAULT COMPANY | COMPANY / INDUSTRY |
| `link` | VARCHAR(255) NULL | 可选关联链接；前端编辑时保留 |
| `create_time` | DATETIME NOT NULL | 发布时间，列表倒序 |

### 3.7 produce_categories · 农产品展示分类

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | BIGINT PK AUTO_INCREMENT | 分类 ID |
| `slug` | VARCHAR(60) NOT NULL UNIQUE | 页面标识；小写字母、数字和连字符 |
| `name` | VARCHAR(50) NOT NULL | 分类名称 |
| `image` | VARCHAR(255) NULL | 图片 URL |
| `description` | VARCHAR(2000) NOT NULL DEFAULT '' | 分类介绍 |

该表是展示型“产品中心”，不是 `products` 农资目录的分类外键。

### 3.8 gallery_photos · 首页图集

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | BIGINT PK AUTO_INCREMENT | 照片 ID |
| `title` | VARCHAR(100) NOT NULL | 标题 |
| `image` | VARCHAR(255) NOT NULL | 图片 URL |
| `description` | VARCHAR(500) NOT NULL DEFAULT '' | 图片说明 |

### 3.9 accounts · 账目预留表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 账目 ID |
| `user_id` | INT NOT NULL FK → users.id | 用户 |
| `type` | VARCHAR(10) NOT NULL | 注释表示收入/支出，未实现枚举校验 |
| `amount` | DECIMAL(10,2) NOT NULL | 金额 |
| `remark` | VARCHAR(255) NULL | 备注 |
| `create_time` | DATETIME NOT NULL | 创建时间 |

当前没有 Entity、Mapper、Service、Controller 或前端页面使用该表。

### 3.10 price_records · 价格历史预留表

| 字段 | 类型 / 约束 | 说明 |
|---|---|---|
| `id` | INT PK AUTO_INCREMENT | 记录 ID |
| `product_id` | INT NOT NULL FK → products.id | 农资 |
| `price` | DECIMAL(10,2) NOT NULL | 历史价格 |
| `create_time` | DATETIME NOT NULL | 记录时间 |

当前没有价格写入逻辑；`ProductService.delete` 会调用 `PriceRecordMapper.countByProductId`，存在记录时禁止删除农资。

## 4. 键、索引与约束总结

| 类型 | 当前定义 |
|---|---|
| 主键 | 所有表均有自增 `id` 主键 |
| 唯一键 | `users.username`、`produce_categories.slug` |
| 外键 | reservations/rentals 到 users 与商品表；accounts 到 users；price_records 到 products |
| 未建外键 | `reservations.reviewer_id`、`rentals.reviewer_id` |
| 应用层约束 | 正数数量、非负价格/库存、状态白名单、时间先后、拒绝原因、图片 URL、slug 格式 |
| 查询索引注意 | 除主键、唯一键和外键相关索引外，脚本未显式为状态、创建时间、租借时段等查询增加组合索引 |

`products.category`、`role`、`status`、`notifications.category` 都是 VARCHAR，不是数据库 ENUM；合法性主要由应用层保证。

## 5. 初始化数据

执行 [init.sql](../../sql/init.sql) 后：

- 插入 4 条农资、3 条农具、3 条图集照片。
- 不创建默认用户或管理员；需在系统注册后手动将目标用户角色更新为 ADMIN。
- 不插入新闻、农产品分类、预定、租借、账目或价格记录。
- 图集示例 URL 对应前端 `public/images/produce/` 中的静态文件。

**重复执行注意**：建表使用 `IF NOT EXISTS`，但农资、农具和图集的 INSERT 没有去重判断；对同一数据库重复执行完整 init.sql 可能重复插入示例数据。全新环境建议只执行一次。

## 6. 迁移脚本与顺序

旧数据库按文件名顺序执行：

| 顺序 | 脚本 | 作用 | 重复执行/升级注意 |
|---|---|---|---|
| 001 | [001_add_product_stock.sql](../../sql/migrations/001_add_product_stock.sql) | 为 products 增加 stock，默认 0 | 通过 information_schema 检查列；旧数据库存量为 0，上线前必须按实际库存及已占用量校正 |
| 002 | [002_add_review_metadata.sql](../../sql/migrations/002_add_review_metadata.sql) | 给 reservations/rentals 增加 reviewer_id、review_comment、review_time | 每列都有存在性检查；不新增外键 |
| 003 | [003_add_news_category.sql](../../sql/migrations/003_add_news_category.sql) | 给 notifications 增加 category，默认 COMPANY | 有列存在性检查；旧新闻自动归为合作社通知 |
| 004 | [004_widen_product_prices.sql](../../sql/migrations/004_widen_product_prices.sql) | products.price 和 tools.price 改为 DECIMAL(10,2) | 直接 ALTER，没有列存在性判断；执行前应备份并确认旧值可安全转换 |
| 005 | [005_add_produce_categories.sql](../../sql/migrations/005_add_produce_categories.sql) | 建农产品分类表并插入三个默认分类 | 建表和按 slug 插入有保护 |
| 006 | [006_remove_default_produce_categories.sql](../../sql/migrations/006_remove_default_produce_categories.sql) | 删除 005 插入且仍完全匹配默认值的三条分类 | 只删默认示例，不删表；已被管理员修改过的分类因字段不完全匹配而保留 |
| 007 | [007_add_gallery_photos.sql](../../sql/migrations/007_add_gallery_photos.sql) | 建图集表并按图片路径插入三条默认图集 | 建表有 IF NOT EXISTS，插入按 image 去重 |

顺序执行 005 和 006 后，升级库默认分类会被清理，管理员需要按实际业务自行新增。新装环境直接使用 init.sql，不需要再跑这些迁移。

## 7. 业务查询与数据一致性

### 7.1 农资库存一致性

- 扣减 SQL 自带 `stock >= quantity`，并影响行数判断是否成功。
- 创建预定和审核都在事务中；任一步失败会回滚。
- 管理员修改农资资料不会绕过库存流转。
- 删除有历史预定的农资会被 Service 预先拒绝，同时数据库外键提供最终保护。

### 7.2 农具时段库存一致性

- 同一农具申请通过 `FOR UPDATE` 串行检查。
- 占用统计条件为状态 PENDING/APPROVED 且时间区间重叠。
- 审核状态通过条件 UPDATE 保证只能流转一次。

### 7.3 列表与汇总

- 新闻按创建时间倒序；分类按 ID 升序；图集按 ID 倒序。
- 待审预定/租借联表 users 与商品表，名称缺失时 `COALESCE(...,'未知')`。
- 管理员全社汇总仅含已审核记录；单农户详情包含其全部状态记录。
- 当前没有数据库分页，数据量增大后需要同时考虑分页与查询索引。
