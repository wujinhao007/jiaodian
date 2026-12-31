# 纳雍县八零版种养殖农民专业合作社 —— 农业合作社线上平台

一个前后端分离的农业合作社业务对接平台：农户线上提交**农资预定**、**农具租借**申请，合作社管理员统一**审核订单**、**上架农资/农具**、**发布分类新闻**，替代传统微信群对接，让业务流程清晰可管。

## 目录结构

```
├── jiaodian/          # 后端：Spring Boot + MyBatis-Plus + MySQL
├── jiaodian-web/      # 前端：Vue 3 + Vite
└── sql/init.sql       # 数据库初始化脚本（建表 + 测试数据）
```

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Java 17.0.3.1、Spring Boot 4.2.0、MyBatis-Plus 3.5.19、MySQL 26.10.0、JWT（java-jwt 4.4.0）、BCrypt 密码哈希 |
| 前端 | Vue 3.5.48、Vite 8.4.5、Vue Router 4.6.5、axios 1.23.0（Node.js 22.23.4） |
| 架构 | 前后端分离；后端分层（Controller / Service / Mapper）；RESTful 接口；统一响应体 Result、全局异常处理、JWT 拦截器统一鉴权 |

## 功能

- 用户注册 / 登录（JWT 无状态认证）
- 角色权限：管理员（ADMIN）、农户（FARMER）；审核、上架、发布合作社通知和行业新闻仅管理员可用
- 农资预定：农户提交预定并暂占库存 → 管理员审核（拒绝需填写原因，库存随后释放）→ 农户查看结果；库存由系统根据预定流转，管理员编辑农资资料时不能直接改库存
- 农具租借：农户提交租借（含借出/归还时间）→ 管理员审核
- 资料完善提醒：农户未填写姓名、电话、地址时，提交农资预定或农具租借会先跳转到个人中心完善资料，保存后自动返回原页面继续办理
- 管理员农户管理：在个人中心查看农户姓名、电话、地址及其农资预定/农具租借明细，可按姓名与地址筛选农户名册并一键导出，可删除没有业务记录的农户账号；已审核业务汇总（农资/农具）支持按地址、农资或农具、审核结果、完成状态叠加筛选，并按当前筛选结果导出为本地 Excel 表格（.xlsx）
- 管理员代下单：管理员可选择指定农户，代替其提交农资预定或农具租借，订单同样进入审核流程
- 数据统计与经营分析：管理员在个人中心进入「数据统计」，查看首页概览、库存预警、业务完成进度与审核效率、农资销量与农具租借排行、经营营收与月度趋势、农户盈利排行与困难农户名单（支持导出），并维护农产品收购与救助金发放台账
- 统计口径：合作社总收入 = 审核通过的农资预定金额 + 农具租借金额；总支出 = 农产品收购金额 + 救助金发放金额；净利润 = 总收入 − 总支出；农户净收益 = 该农户收购收入 − 审核通过的农资与农具支出；所有统计默认展示本年度，并支持自定义时间范围
- 新闻通知：管理员选择“合作社通知”或“行业新闻”发布，可在正文中插入图片和链接，并可上传视频，用户按分类浏览
- 新闻图片支持上传 PNG/JPG/GIF/WebP，单张不超过 5 MB；视频支持 MP4/WebM，单个不超过 50 MB；文件默认保存在后端运行目录的 `uploads/news` 与 `uploads/videos`，可通过 `JIAODIAN_UPLOAD_DIR` 设置存储目录
- 产品图片：管理员可为农资和农具粘贴图片链接或上传本地图片；仅支持 PNG/JPG/GIF/WebP，单张不超过 5 MB，文件默认保存在 `uploads/catalog`
- 产品中心管理：管理员可自由新增、编辑和删除农产品分类；顶部产品中心导航根据分类自动生成，分类图片支持粘贴链接或本地上传
- 关于我们：独立的关于我们页面（`/about`），与首页共用满宽版式并带轮播横幅，包含合作社简介、精美图集与联系我们
- 产品中心：品类目录（可自定义分类名称、介绍、图片），分类详情页展示该品类的品种明细（品种名称、实拍图片与介绍），点击品种卡片可进入品种详情页；品种由管理员在产品中心管理中维护
- 精美图集管理：管理员可新增、编辑、删除图集照片，图片支持链接或本地上传，也可为图集附加视频；首页与关于我们页面图集自动同步管理结果，点击任意图集可放大查看大图或播放视频
- 登录凭证：JWT 有效期 30 天，剩余不足 15 天时后端会在响应头下发新令牌，前端自动替换本地旧令牌，长期使用无需重复登录
- 前端五大访客入口：网站首页、新闻通知、产品中心、业务办理、关于我们，均为满宽轮播 + 首页同款版式；个人中心与管理后台按角色显示

## 快速启动

### 1. 准备数据库

本地安装 MySQL，然后执行初始化脚本：

```bash
mysql -u root -p < sql/init.sql
```

脚本会创建 `jiaodian` 库、全部数据表，并插入农资/农具的测试数据。

已有数据库升级时，按顺序执行 `sql/migrations/001_add_product_stock.sql`、
`sql/migrations/002_add_review_metadata.sql`、`sql/migrations/003_add_news_category.sql`、
`sql/migrations/004_widen_product_prices.sql`、`sql/migrations/005_add_produce_categories.sql`、
`sql/migrations/006_remove_default_produce_categories.sql`、`sql/migrations/007_add_gallery_photos.sql`、
`sql/migrations/008_add_transaction_completion.sql`、`sql/migrations/009_add_produce_varieties.sql`、
`sql/migrations/010_add_ledger_and_memos.sql`、`sql/migrations/011_add_order_price_snapshot.sql`、
`sql/migrations/012_add_media_video.sql` 与 `sql/migrations/013_add_statistics.sql`。
数据统计迁移会为农资和农具增加库存预警阈值（默认分别为 100 和 5），并创建农产品收购与救助金发放两张流水表。
库存迁移后请先核对并设置真实库存，再接受新的预定。新闻分类迁移会将旧通知归为“合作社通知”。
价格迁移会将农资和农具的价格列调整为 `DECIMAL(10,2)`，上限为 `99,999,999.99`。
产品中心迁移会创建分类表并移除未自定义的旧示例分类；管理员可在个人中心自行添加分类，顶部导航会自动同步。

### 2. 启动后端

- 用 IDEA 打开 `jiaodian` 目录，等待 Maven 依赖加载完成；
- 在运行环境配置 `DB_USERNAME`、`DB_PASSWORD`，并设置至少 32 个 UTF-8 字节的随机 `JIAODIAN_JWT_SECRET`；应用不提供数据库密码或 JWT 密钥的默认值，缺少有效 JWT 密钥时会拒绝启动；
- 如果曾使用或发布过旧 JWT 密钥，请立即换成全新随机值；更换密钥会使已签发令牌失效。部署时应通过 IDE/服务运行环境注入这些变量，切勿写入版本库。
- 运行 `JiaodianApplication`，看到 `Started JiaodianApplication` 即成功，端口 8080。

### 3. 启动前端

```bash
cd jiaodian-web
npm install
npm run dev
```

浏览器打开 http://localhost:5173 ，端口 5173（前端通过 Vite 代理访问后端，无需处理跨域）。

### 4. 创建管理员账号

系统中农户账号可自行注册；管理员账号需要手动创建：

1. 在注册页（或注册接口）注册一个账号，如 `admin / admin123`；
2. 数据库执行：`UPDATE users SET role = 'ADMIN' WHERE username = 'admin';`
3. 用该账号登录，导航栏即出现"管理后台"入口。

## 接口一览

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | /auth/register | 用户注册 | 公开 |
| POST | /auth/login | 登录，返回 JWT | 公开 |
| GET | /products | 农资列表 | 公开 |
| GET | /products/{id} | 农资详情 | 公开 |
| POST | /products/images | 上传农资/农具图片 | 管理员 |
| POST | /reservations | 提交农资预定 | 登录 |
| GET | /reservations/mine | 我的预定 | 登录 |
| GET | /reservations/pending | 待审核预定列表 | 管理员 |
| PUT | /reservations/{id}/review | 审核预定 | 管理员 |
| GET | /tools | 农具列表 | 公开 |
| GET | /tools/{id} | 农具详情 | 公开 |
| POST | /rentals | 提交农具租借 | 登录 |
| GET | /rentals/pending | 待审核租借列表 | 管理员 |
| PUT | /rentals/{id}/review | 审核租借 | 管理员 |
| GET | /notifications?category=COMPANY | 合作社通知列表（不传分类时返回全部） | 公开 |
| GET | /notifications?category=INDUSTRY | 行业新闻列表 | 公开 |
| POST | /notifications | 发布合作社通知或行业新闻（请求包含 category） | 管理员 |
| PUT | /notifications/{id} | 修改新闻 | 管理员 |
| DELETE | /notifications/{id} | 删除新闻 | 管理员 |
| GET | /admin/farmers | 农户名册 | 管理员 |
| GET | /admin/farmers/{id}/transactions | 某位农户的农资/农具业务明细 | 管理员 |
| GET | /admin/transactions | 已审核农资预定与农具租借汇总 | 管理员 |
| PUT | /admin/transactions/{recordType}/{id}/completion | 标记农资（products）或农具（tools）记录为已完成/未完成 | 管理员 |
| POST | /admin/reservations | 管理员为指定农户代下农资预定 | 管理员 |
| POST | /admin/rentals | 管理员为指定农户代下农具租借 | 管理员 |
| POST | /notifications/videos | 上传新闻视频（MP4/WebM） | 管理员 |
| POST | /gallery-photos/videos | 上传图集视频（MP4/WebM） | 管理员 |
| DELETE | /users/{id} | 删除农户账号（存在业务记录时返回 409） | 管理员 |
| GET | /admin/statistics/dashboard | 首页数据概览（农户、待审核、库存预警、收支） | 管理员 |
| GET | /admin/statistics/stock-warning | 库存预警列表（type=all/product/tool，分页） | 管理员 |
| GET | /admin/statistics/business-progress | 业务完成进度 | 管理员 |
| GET | /admin/statistics/review-efficiency | 审核效率（平均审核与等待时长） | 管理员 |
| GET | /admin/statistics/product-rank | 农资销量/销售额排行 | 管理员 |
| GET | /admin/statistics/tool-rank | 农具租借利用率排行 | 管理员 |
| GET | /admin/statistics/revenue-overview | 合作社营收概览 | 管理员 |
| GET | /admin/statistics/farmer-profit-rank | 农户净收益排行（分页、搜索、排序） | 管理员 |
| GET | /admin/statistics/farmer/{id}/profit-detail | 单农户收支全明细 | 管理员 |
| GET | /admin/statistics/poor-farmers | 低收益/亏损农户名单（按阈值筛选） | 管理员 |
| GET | /admin/statistics/monthly-trend | 月度订单与营收趋势 | 管理员 |
| GET | /admin/statistics/category-distribution | 收入或支出的分类占比 | 管理员 |
| GET | /admin/purchases | 农产品收购台账列表（农户、时间、品种筛选，分页） | 管理员 |
| POST | /admin/purchases | 新增收购记录（总金额自动计算） | 管理员 |
| PUT | /admin/purchases/{id} | 编辑收购记录 | 管理员 |
| DELETE | /admin/purchases/{id} | 删除收购记录 | 管理员 |
| GET | /admin/relief-fund | 救助金发放台账列表（农户、时间筛选，分页） | 管理员 |
| POST | /admin/relief-fund | 新增救助金发放记录 | 管理员 |
| DELETE | /admin/relief-fund/{id} | 删除救助金发放记录 | 管理员 |

> 除注册/登录及农资、农具、通知的 GET 只读目录外，其他接口需携带请求头 `Authorization: Bearer <token>`。农资预定提交时暂占库存，审核拒绝时释放。
