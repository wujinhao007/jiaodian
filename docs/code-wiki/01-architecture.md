# 01 · 项目整体架构与核心调用链

[返回 Wiki 首页](README.md)

## 1. 架构风格

项目采用典型的**前后端分离 + 后端经典三层架构**：

- 前端是 Vue 3 单页应用（SPA），负责页面展示、表单校验、路由守卫和用户交互。
- 后端是单体 Spring Boot 应用，Controller 处理 HTTP 绑定，Service 负责权限与业务规则，Mapper 负责 SQL。
- MySQL 是唯一业务数据库；上传图片保存到后端文件系统，数据库仅保存图片 URL。
- JWT 提供无状态身份认证，但管理员授权不是无状态的：Service 会根据 token 中的用户 ID 再查询 `users.role`。

后端没有拆分为微服务，没有独立缓存、消息队列、搜索服务或对象存储。

## 2. 运行时组成与请求路径

```mermaid
flowchart TB
    subgraph Browser[浏览器]
        Views[Vue Views / Components]
        Router[Vue Router 守卫]
        Storage[localStorage\ntoken + user]
        Views --> Router
        Views <--> Storage
    end

    subgraph Frontend[前端进程]
        Views --> Axios[axios 实例全局默认值与拦截器]
        Axios -->|/api/*| Vite[Vite Dev Proxy\n开发环境]
    end

    subgraph Backend[Spring Boot :8080]
        Interceptor[JwtInterceptor]
        Controller[Controller]
        Service[Service]
        Mapper[Mapper]
        Advice[GlobalExceptionHandler]
        Static[静态资源映射]
        Interceptor --> Controller --> Service --> Mapper
        Controller -.异常.-> Advice
        Service -.异常.-> Advice
    end

    Vite -->|去掉 /api 前缀| Interceptor
    Mapper --> DB[(MySQL)]
    Service --> Files[(uploads 文件目录)]
    Static --> Files
```

关键配置见 [vite.config.js](../../jiaodian-web/vite.config.js)、[main.js](../../jiaodian-web/src/main.js)、[WebConfig.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/WebConfig.java)。

### 2.1 开发与生产路径差异

| 项目 | 开发环境 | 生产部署需要满足的条件 |
|---|---|---|
| 页面地址 | `http://localhost:5173` | 静态服务器托管 `dist/` |
| API 地址 | 同源 `/api/*` | 建议保持同源 `/api/*`，由反向代理转发到后端 |
| 后端地址 | 代理到 `http://localhost:8080` | 默认仍为 8080，可用 Spring Boot 标准配置覆盖 |
| 代理路径 | 转发前剥除 `/api` | 生产代理也必须剥除 `/api`，或等价配置后端前缀 |
| History 路由 | Vite 自动处理 SPA 回退 | 静态服务器需将未知页面路径回退到 `index.html` |
| 上传图片 | 返回 `/api/uploads/...`，经同一代理访问 | 必须同时保证 API 代理与后端上传目录持久化 |

## 3. 后端分层与职责

```mermaid
flowchart LR
    HTTP[HTTP 请求] --> INT[HandlerInterceptor\n身份认证]
    INT --> CTL[Controller\n参数绑定 / Result 包装]
    CTL --> SVC[Service\n权限 / 校验 / 事务 / 业务规则]
    SVC --> MAP[Mapper\n通用 CRUD / 自定义 SQL]
    MAP --> DB[(MySQL)]
    SVC --> FILE[ImageStorageService\n文件签名识别 / UUID 存储]
    CTL --> VO[Entity / VO]
    SVC --> DTO[DTO 输入校验]
    CTL --> RES[Result<T>]
```

| 层 | 主要职责 | 不应承担的职责 |
|---|---|---|
| `config` / `util` | 注册拦截器、校验 JWT、映射上传目录 | 具体业务授权和订单处理 |
| `controller` | 路径映射、`@Valid`、`@RequestAttribute("userId")`、包装 `Result.success` | 直接操作数据库或实现库存算法 |
| `service` | 管理员校验、业务校验、事务、实体转换、调用 Mapper | 解析 HTTP Header |
| `mapper` | MyBatis-Plus CRUD、联表查询、条件更新和锁查询 | 角色鉴权、跨表业务流程 |
| `entity` | 表字段映射，Lombok 生成访问器 | 请求参数校验 |
| `dto` | 限制客户端可输入字段、Bean Validation | 持久化逻辑 |
| `vo` | 登录结果、带名称列表、管理员业务汇总 | 数据写入 |
| `common` | 统一响应、业务异常、异常到 HTTP 响应的转换 | 具体领域规则 |

## 4. 鉴权与授权架构

### 4.1 两阶段检查

1. **身份认证**：除登录、注册和公开 GET 白名单外，[JwtInterceptor.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/JwtInterceptor.java) 要求 `Authorization: Bearer <token>`；[JwtUtil.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/util/JwtUtil.java) 验证 HMAC256 签名与有效期，并把 `userId` 写入请求属性。
2. **业务授权**：需要 ADMIN 的 Service 方法调用各自的 `requireAdmin(userId)`，实时读取数据库用户角色。普通登录接口只验证 token，不代表拥有管理员权限。

### 4.2 前端权限只是体验层

[router/index.js](../../jiaodian-web/src/router/index.js) 根据本地 `token` 和 `user.role` 控制路由可见性，但真正安全边界在后端。修改浏览器本地数据不能绕过 Service 的数据库角色校验。

### 4.3 公开读取白名单

仅以下 GET 请求无需 token：

- `/products`、`/products/{数字 id}`
- `/tools`、`/tools/{数字 id}`
- `/produce-categories`、`/produce-categories/{slug}`
- `/gallery-photos`
- `/notifications`
- `/uploads/news/**`、`/uploads/catalog/**`

登录和注册路径由拦截器注册时直接排除。`GET /`、`GET /me`、用户管理、个人申请记录等不在白名单中，仍需登录。

## 5. 核心业务调用链

### 5.1 农资预定与审核

```mermaid
sequenceDiagram
    actor F as 农户
    participant UI as ProductDetail.vue
    participant C as ReservationController
    participant S as ReservationService
    participant PM as ProductMapper
    participant RM as ReservationMapper
    actor A as 管理员

    F->>UI: 选择数量并提交
    UI->>C: POST /api/reservations
    C->>S: create(userId, request)
    S->>PM: reserveStock(productId, quantity)
    Note over PM: UPDATE ... SET stock=stock-q<br/>WHERE stock>=q
    PM-->>S: 1=成功，0=不存在或库存不足
    S->>RM: insert(PENDING)
    RM-->>UI: 返回预定单并跳转“我的预定”

    A->>C: PUT /reservations/{id}/review
    C->>S: review(adminId, id, APPROVED/REJECTED)
    S->>RM: updatePendingStatus(...)
    Note over RM: 仅 PENDING 可更新，防止重复审核
    alt 审核拒绝
        S->>PM: restoreStock(productId, quantity)
    else 审核通过
        Note over S: 库存保持已扣减状态
    end
```

关键类：[ReservationService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ReservationService.java)、[ProductMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ProductMapper.java)、[ReservationMapper.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper/ReservationMapper.java)。

**库存语义**：`products.stock` 是当前可继续申请的剩余量，包含对 PENDING 的暂占；没有“已领取 / 已完成 / 已取消”后续状态。

### 5.2 农具租借与审核

```mermaid
sequenceDiagram
    actor F as 农户
    participant UI as ToolDetail.vue
    participant S as RentalService
    participant TM as ToolMapper
    participant RM as RentalMapper
    actor A as 管理员

    F->>UI: 选择数量、开始和归还时间
    UI->>S: POST /rentals
    S->>TM: SELECT ... FOR UPDATE
    S->>RM: sumReservedQuantity(toolId, start, end)
    Note over RM: 统计 PENDING + APPROVED<br/>start_time < 新 end 且 end_time > 新 start
    S->>S: 已占用 + 新申请 <= tools.stock ?
    S->>RM: insert(PENDING)
    A->>S: 审核通过或拒绝
    S->>RM: 条件更新 PENDING 状态
```

农具不执行 `stock = stock - quantity`；`tools.stock` 表示某时段可分配的总数量，实际可用量由“总库存 − 重叠时段占用量”推导。拒绝申请后，其记录不再参与占用汇总，因此无需额外回补库存。

### 5.3 登录会话

```mermaid
sequenceDiagram
    participant L as Login.vue
    participant U as UserService
    participant J as JwtUtil
    participant B as 浏览器 localStorage
    participant A as axios 请求拦截器

    L->>U: POST /auth/login
    U->>U: 查询用户 + BCrypt.matches
    U->>J: createToken(userId)
    J-->>L: token（7 天有效）+ user
    L->>B: 保存 token 与 user
    Note over A: 后续请求自动加入 Bearer token
    A->>B: 非认证请求收到 401 且本地有 token 时清理会话
```

## 6. 主要模块依赖关系

| 上游模块 | 直接依赖 | 数据/能力输出 |
|---|---|---|
| `UserController` | `UserService` | 用户 CRUD、个人资料、注册登录、当前用户 ID |
| `UserService` | `UserMapper`、`JwtUtil`、BCrypt | 用户持久化、JWT 签发 |
| `ProductController` | `ProductService` | 农资目录、管理与 catalog 图片上传 |
| `ProductService` | `ProductMapper`、`ReservationMapper`、`PriceRecordMapper`、`UserMapper`、`ImageStorageService` | 农资 CRUD、删除保护、图片存储 |
| `ReservationController` | `ReservationService` | 预定创建、个人列表、待审列表、审核 |
| `ReservationService` | `ReservationMapper`、`ProductMapper`、`UserMapper` | 库存暂占/释放、状态流转 |
| `ToolController` | `ToolService` | 农具目录与管理 |
| `ToolService` | `ToolMapper`、`RentalMapper`、`UserMapper` | 农具 CRUD、租借历史删除保护 |
| `RentalController` | `RentalService` | 租借申请、个人列表、待审列表、审核 |
| `RentalService` | `RentalMapper`、`ToolMapper`、`UserMapper` | 时段库存计算、状态流转 |
| `NotificationController` | `NotificationService` | 新闻公开列表与管理 |
| `NotificationService` | `NotificationMapper`、`UserMapper`、`ImageStorageService` | 分类新闻 CRUD、正文图片上传 |
| `ProduceCategoryController` | `ProduceCategoryService` → `ProduceCategoryMapper` / `UserMapper` | slug 分类目录与管理 |
| `GalleryPhotoController` | `GalleryPhotoService` → `GalleryPhotoMapper` / `UserMapper` | 图集公开列表与管理 |
| `AdminManagementController` | `AdminManagementService` → `AdminManagementMapper` / `UserMapper` | 农户名册、个人业务、已审核汇总 |
| 前端 `App.vue` | `/produce-categories` | 全局动态分类导航 |
| 前端各页面 | axios、Vue Router、对应后端 API | 页面级数据加载与操作 |

## 7. 横切能力

### 7.1 统一响应与异常

- 正常响应由 [Result.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/common/Result.java) 包装为 `{ code: 200, message: "success", data: ... }`。
- DTO 校验失败返回 HTTP 400 和首条字段错误。
- [BusinessException.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/common/BusinessException.java) 的业务码同时用于 HTTP 状态和 body.code。
- 未处理异常记录服务端堆栈，对客户端只返回通用 500。
- 拦截器生成的 401 直接写 JSON，不经过 Controller。

### 7.2 文件上传

[ImageStorageService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/ImageStorageService.java) 将上传分为 `news` 与 `catalog` 两个目录：

- 限制单文件最大 5 MiB，Spring multipart 请求最大 6 MB。
- 根据文件头识别 PNG、JPEG、GIF、WebP，而不是信任扩展名。
- UUID 作为新文件名，避免客户端文件名路径问题。
- 返回 `/api/uploads/{目录}/{文件名}`；后端实际资源路径不包含 `/api`。
- 新闻、农资、农具、产品分类、图集都能复用相应上传接口。

### 7.3 事务与并发

- `ReservationService.create/review`、`RentalService.create/review` 使用 `@Transactional`。
- 农资扣减采用带库存条件的原子 UPDATE，避免并发扣成负数。
- 审核采用 `WHERE status='PENDING'` 条件更新，避免两个管理员重复审核。
- 农具创建申请先 `SELECT ... FOR UPDATE` 锁定农具，再汇总重叠租借，串行化同一农具的库存检查。

## 8. 当前架构边界

以下能力是现有实现的真实边界，扩展时不应误认为已经存在：

- 没有分页、排序参数、搜索后端接口；列表大多全量查询，搜索主要由前端完成。
- 没有取消申请、归还确认、领取确认、支付、账务记账流程。
- `accounts` 仅建表预留；`price_records` 当前仅用于阻止删除有价格历史的农资，没有写入业务。
- 农产品分类 `produce_categories` 不与 `products.category` 建外键或自动关联。
- 图片使用本地磁盘，不支持多实例天然共享；生产多实例需要共享存储或改造对象存储。
- 前端直接在各页面调用 axios，没有统一 API service 层或集中式状态仓库。
