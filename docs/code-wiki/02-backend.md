# 02 · 后端模块、关键类与函数

[返回 Wiki 首页](README.md) · 后端根目录：[jiaodian](../../jiaodian)

## 1. 启动、配置与通用基础设施

| 类 / 文件 | 职责 | 关键说明 |
|---|---|---|
| [JiaodianApplication.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/JiaodianApplication.java) | `main(String[] args)` 启动 Spring Boot | 根包为 `com.jiaodian.jiaodian`，组件扫描覆盖所有子包 |
| [HelloController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/HelloController.java) | `welcome()` 处理 `GET /` | 返回欢迎文本；该路径不在公开 GET 白名单，当前需要 JWT |
| [Result.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/common/Result.java) | `success(data)` / `error(code,message)` | 所有 Controller 业务响应的统一外壳 |
| [BusinessException.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/common/BusinessException.java) | 携带业务码的 `RuntimeException` | Service 用 400/401/403/404/409/413 等拒绝请求 |
| [GlobalExceptionHandler.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/common/GlobalExceptionHandler.java) | 全局异常映射 | 参数校验 400、业务异常指定状态、未知异常 500 |
| [WebConfig.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/WebConfig.java) | 注册 JWT 拦截器与静态资源 | 登录注册排除；`/uploads/news/**` 和 `/uploads/catalog/**` 缓存 3600 秒 |
| [JwtInterceptor.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/JwtInterceptor.java) | `preHandle(...)` 统一身份认证 | 成功设置 request.userId，失败直接返回 401 JSON |
| [JwtUtil.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/util/JwtUtil.java) | `createToken(userId)` / `verify(token)` | HMAC256；用户 ID claim；7 天过期；密钥至少 32 个 UTF-8 字节 |
| [application.properties](../../jiaodian/src/main/resources/application.properties) | 数据库、JWT、multipart、上传目录配置 | 支持环境变量覆盖；详见 [运行指南](06-development.md) |

代码主要使用字段注入 `@Autowired`，实体/DTO/VO 通过 Lombok `@Data` 生成 getter、setter 等方法。

## 2. Controller 层

Controller 只做请求绑定、调用 Service 和 `Result.success(...)` 包装。完整路径、参数和权限见 [05-api.md](05-api.md)。

| Controller | 负责领域 | Service |
|---|---|---|
| [UserController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/UserController.java) | 用户、注册登录、个人资料、当前身份 | `UserService` |
| [ProductController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ProductController.java) | 农资目录、上架、编辑、删除、图片上传 | `ProductService` |
| [ReservationController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ReservationController.java) | 农资预定、我的预定、待审列表、审核 | `ReservationService` |
| [ToolController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ToolController.java) | 农具目录与管理 | `ToolService` |
| [RentalController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/RentalController.java) | 农具租借、我的租借、待审列表、审核 | `RentalService` |
| [NotificationController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/NotificationController.java) | 分类新闻 CRUD 与正文图片上传 | `NotificationService` |
| [ProduceCategoryController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ProduceCategoryController.java) | 农产品分类公开读取与管理 | `ProduceCategoryService` |
| [GalleryPhotoController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/GalleryPhotoController.java) | 图集公开读取与管理 | `GalleryPhotoService` |
| [AdminManagementController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/AdminManagementController.java) | 农户名册、农户业务、已审核汇总 | `AdminManagementService` |

## 3. 用户与认证

### 3.1 UserService

源文件：[UserService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/UserService.java)

| 方法 | 行为与关键规则 |
|---|---|
| `register(RegisterRequest)` | 去除用户名首尾空格；预检查重名；密码按 UTF-8 限制最多 72 字节；BCrypt 哈希；角色固定 `FARMER`；数据库唯一键冲突转换为 409 |
| `login(LoginRequest)` | 按 trim 后用户名查询；不存在或密码错误统一返回 401；成功创建 JWT 并返回 `LoginResult(token,user)` |
| `updateProfile(userId, req)` | 当前用户更新姓名、电话、地址；不允许通过该接口修改用户名、角色和密码 |
| `list(userId)` / `getById(userId,id)` | 仅 ADMIN；查询全部用户或指定用户 |
| `update(userId,id,req)` | 仅 ADMIN；只覆盖请求中非 null 的姓名、电话、地址 |
| `delete(userId,id)` | 仅 ADMIN；按主键删除，返回受影响行数 |
| `requireAdmin(userId)` | 私有复用方法；用户不存在或角色不是 ADMIN 均抛 403 |

`User.password` 使用 `@JsonProperty(WRITE_ONLY)`，因此注册、登录和查询响应不会序列化密码哈希。系统没有修改密码、找回密码或刷新 token 接口。

## 4. 农资与预定

### 4.1 ProductService

源文件：[ProductService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ProductService.java)

| 方法 | 行为与关键规则 |
|---|---|
| `list()` / `getById(id)` | 公开查询；详情不存在抛 404 |
| `create(userId, req)` | 管理员创建；复制名称、分类、单位、价格、初始库存、描述、图片 |
| `update(userId,id,req)` | 管理员编辑；调用 `ProductMapper.updateDetails`，**只更新资料，不更新库存** |
| `delete(userId,id)` | 管理员删除；存在任意预定或价格历史时抛 409，保护关联记录 |
| `uploadImage(userId,file)` | 管理员上传到 `catalog`，返回图片 URL |
| `requireAdmin(userId)` | 数据库角色检查，非管理员抛 403 |

虽然 `ProductRequest` 创建和更新共用且都要求 `stock`，更新时该字段不会写入数据库。库存只能由预定创建和拒绝审核流程间接变化。

### 4.2 ReservationService

源文件：[ReservationService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ReservationService.java)

- `create(userId, req)`：`@Transactional`；再次检查正数数量；`reserveStock` 原子扣减；商品不存在返回 404，库存不足返回 409；保存 `PENDING`、用户 ID 和创建时间。
- `review(userId,id,req)`：`@Transactional`；管理员审核；只允许 `APPROVED` / `REJECTED`；仅 `PENDING` 可审；拒绝必须填写非空原因；条件更新防止重复审核；拒绝后 `restoreStock`。
- `listPending(userId)`：管理员查询待审 VO，附用户与农资名称。
- `listMine(userId)`：查询 token 对应用户的全部预定，附农资名称。

状态流转：

```text
创建并扣库存 → PENDING ──审核通过──> APPROVED（库存不变化）
                    └────审核拒绝───> REJECTED（库存回补）
```

## 5. 农具与租借

### 5.1 ToolService

源文件：[ToolService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ToolService.java)

| 方法 | 行为与关键规则 |
|---|---|
| `list()` / `getById(id)` | 公开查询；不存在抛 404 |
| `create(userId,req)` | 管理员创建，包含初始总库存与图片 |
| `update(userId,id,req)` | 管理员直接更新名称、单位、租金、**库存**、描述和图片 |
| `delete(userId,id)` | 管理员删除；存在租借历史时抛 409 |

与农资不同，农具管理员可以直接编辑 `stock`，因为它表示时段库存容量，而非随时递减的剩余数量。

### 5.2 RentalService

源文件：[RentalService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/RentalService.java)

- `create(userId,req)`：检查数量与 `endTime > startTime`；`selectByIdForUpdate` 锁定农具；汇总同一农具在重叠时间内的 PENDING/APPROVED 数量；超出 `tools.stock` 返回 409；插入 PENDING。
- 时间重叠公式：`existing.start_time < new.endTime && existing.end_time > new.startTime`。首尾相接的时段不冲突。
- `review(...)`：与预定审核类似，但拒绝后不修改 `tools.stock`；状态改变后 SQL 汇总会自动排除 REJECTED。
- `listPending(...)` / `listMine(...)`：分别提供管理员待审和用户本人租借 VO。

后端只要求归还时间晚于开始时间，未限制开始时间必须晚于服务器当前时间；前端日期控件设置当天为最小日期。

## 6. 内容管理模块

### 6.1 NotificationService

源文件：[NotificationService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/NotificationService.java)

- `create/update/delete` 均要求 ADMIN；更新或删除不存在记录返回 404。
- `normalizeCategory` 将分类 trim 并转大写，只接受 `COMPANY` 和 `INDUSTRY`。
- `list(category)` 可按分类过滤，按 `create_time DESC` 排序；不传分类返回全部。
- `uploadImage` 仅 ADMIN，保存到 `news` 目录。
- 创建时间由服务端生成；更新不修改创建时间。

### 6.2 ProduceCategoryService

源文件：[ProduceCategoryService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ProduceCategoryService.java)

- `list()` 按 ID 升序；`getBySlug(slug)` 不存在返回 404。
- `create/update/delete` 仅 ADMIN。
- `applyRequest` trim 文本；空图片转 null，空描述转空字符串。
- `ensureSlugAvailable` 预检查 slug 唯一性，更新时排除自身；同时捕获数据库唯一键冲突返回 409。

### 6.3 GalleryPhotoService

源文件：[GalleryPhotoService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/GalleryPhotoService.java)

- `list()` 按 ID 倒序，新照片优先。
- 新增、编辑、删除仅 ADMIN；编辑和删除前先检查存在性。
- `applyRequest` trim 标题和图片 URL；描述可空并归一化为空字符串。

### 6.4 ImageStorageService

源文件：[ImageStorageService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ImageStorageService.java)

| 方法 | 说明 |
|---|---|
| `storeNewsImage(file)` | 保存到 `{upload-dir}/news` |
| `storeCatalogImage(file)` | 保存到 `{upload-dir}/catalog`，服务农资、农具、分类和图集上传 |
| `getNewsImageDirectory()` / `getCatalogImageDirectory()` | 供 `WebConfig` 注册静态资源目录 |
| `store(file,directoryName)` | 私有核心方法；空文件/大小检查、读取字节、格式识别、UUID 命名、`CREATE_NEW` 写入 |
| `detectImageExtension(bytes)` | 私有文件头识别，返回 `.png/.jpg/.gif/.webp` 或 null |

删除新闻、商品、分类或图集记录不会自动删除对应物理图片。

## 7. 管理员业务汇总

源文件：[AdminManagementService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/AdminManagementService.java)、[AdminManagementMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/AdminManagementMapper.java)

- `listFarmers(adminId)`：只返回 `role=FARMER`，按 ID 升序。
- `getFarmerActivity(adminId,farmerId)`：验证目标确为农户；返回 `FarmerActivityVO(farmer,transactions)`；该用户全部预定与租借均包含，包括 PENDING。
- `listCompletedTransactions(adminId)`：`UNION ALL` 合并农资与农具记录，只包含 APPROVED/REJECTED，按 `transactionTime DESC,id DESC`。
- `transactionTime` 取 `COALESCE(review_time,create_time)`；`recordType` 使用“农资购买”或“农具租借”。

## 8. Mapper 数据访问层

| Mapper | 继承/自定义能力 |
|---|---|
| [UserMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/UserMapper.java) | `BaseMapper<User>`，通用 CRUD |
| [ProductMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ProductMapper.java) | 通用 CRUD；`updateDetails` 排除库存；`reserveStock` 条件扣减；`restoreStock` 回补 |
| [ReservationMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ReservationMapper.java) | 通用 CRUD；待审和本人联表 VO；`updatePendingStatus` 条件审核 |
| [ToolMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ToolMapper.java) | 通用 CRUD；`selectByIdForUpdate` 行锁 |
| [RentalMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/RentalMapper.java) | 通用 CRUD；待审/本人联表 VO；重叠时段占用汇总；条件审核 |
| [NotificationMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/NotificationMapper.java) | `BaseMapper<Notification>` |
| [ProduceCategoryMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ProduceCategoryMapper.java) | `BaseMapper<ProduceCategory>` |
| [GalleryPhotoMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/GalleryPhotoMapper.java) | `BaseMapper<GalleryPhoto>` |
| [AdminManagementMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/AdminManagementMapper.java) | 两段业务 SELECT 常量及 UNION ALL 汇总查询 |
| [PriceRecordMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/PriceRecordMapper.java) | `countByProductId`，仅用于农资删除保护 |

实体到表的映射依赖 `@TableName`，主键使用 `@TableId(type=IdType.AUTO)`；下划线字段到 camelCase 属性由 MyBatis 默认映射机制处理。

## 9. Entity 数据模型

| Entity → 表 | 字段 |
|---|---|
| [User.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/User.java) → `users` | `id, username, password(write-only), role, name, phone, address, leader` |
| [Product.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/Product.java) → `products` | `id, name, category, image, unit, price(BigDecimal), stock, description` |
| [Reservation.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/Reservation.java) → `reservations` | `id, userId, productId, quantity, createTime, status, reviewerId, reviewComment, reviewTime` |
| [Tool.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/Tool.java) → `tools` | `id, name, image, unit, price(BigDecimal), description, stock` |
| [Rental.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/Rental.java) → `rentals` | `id, userId, toolId, quantity, startTime, endTime, createTime, status, reviewerId, reviewComment, reviewTime` |
| [Notification.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/Notification.java) → `notifications` | `id, title, content, category, link, createTime` |
| [ProduceCategory.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/ProduceCategory.java) → `produce_categories` | `id, slug, name, image, description` |
| [GalleryPhoto.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/entity/GalleryPhoto.java) → `gallery_photos` | `id, title, image, description` |

`accounts` 和 `price_records` 没有对应 Entity；后者只有轻量 Mapper 查询。

## 10. DTO 输入模型与校验

| DTO | 字段与主要约束 |
|---|---|
| [RegisterRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/RegisterRequest.java) | username 非空、3～50；password 非空、8～72 字符，Service 再限制 72 UTF-8 字节 |
| [LoginRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/LoginRequest.java) | username 非空、最多 50；password 非空、最多 72 |
| [ProfileRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ProfileRequest.java) | name 最多 50；phone 允许空或 7～20 位指定电话字符；address 最多 255 |
| [ProductRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ProductRequest.java) | name/category/unit 非空；price ≥ 0、8 位整数+2 位小数；stock ≥ 0；description ≤ 2000；image ≤ 255 |
| [ToolRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ToolRequest.java) | 与农资类似但无 category；price 表示租金 |
| [ReservationRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ReservationRequest.java) | productId 非 null；quantity 非 null 且 > 0 |
| [RentalRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/RentalRequest.java) | toolId、quantity、startTime、endTime 必填；quantity > 0；时间顺序由 Service 校验 |
| [ReviewRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ReviewRequest.java) | status 只允许 APPROVED/REJECTED；comment 最多 500；拒绝原因非空由 Service 校验 |
| [NotificationRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/NotificationRequest.java) | title/content 非空；category 只允许 COMPANY/INDUSTRY；link 可选 |
| [ProduceCategoryRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/ProduceCategoryRequest.java) | slug 为小写字母/数字/连字符且 ≤ 60；name ≤ 50；image 限 http(s) 或站内绝对路径；description ≤ 2000 |
| [GalleryPhotoRequest.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/dto/GalleryPhotoRequest.java) | title ≤ 100；image 必填且限 http(s) 或站内路径；description ≤ 500 |

## 11. VO 输出模型

| VO | 用途与字段 |
|---|---|
| [LoginResult.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/vo/LoginResult.java) | `token, user`，登录响应 |
| [ReservationVO.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/vo/ReservationVO.java) | 预定 ID、用户/农资名称、数量、状态、创建时间、审核意见和时间 |
| [RentalVO.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/vo/RentalVO.java) | 租借 ID、用户/农具名称、数量、起止时间、状态、创建及审核信息 |
| [FarmerActivityVO.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/vo/FarmerActivityVO.java) | `farmer` 与 `transactions`，农户详情 |
| [FarmerTransactionVO.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/vo/FarmerTransactionVO.java) | 业务类型、农户联系资料、项目、数量、状态、申请/审核/交易时间、审核意见、租借起止时间 |

## 12. 测试结构

后端测试位于 [src/test/java](../../jiaodian/src/test/java/com/jiaodian/jiaodian)，主要包括：

- Service 单元测试：用户、农资、预定、农具、租借、新闻、分类、图集、图片存储、管理员汇总。
- Controller 独立 MVC 测试：请求校验、用户注册、预定、农资、农具、分类、图集及其他请求模型。
- `JwtInterceptorTest`：公开路径、缺失/有效 token 等拦截行为。
- `JiaodianApplicationTests`：使用测试 JWT 密钥加载 Spring 上下文。

具体执行方式见 [06-development.md](06-development.md#5-测试与验证)。
