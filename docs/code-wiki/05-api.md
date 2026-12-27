# 05 · REST API 参考

[返回 Wiki 首页](README.md)

## 1. 通用约定

### 1.1 基础路径

- 后端直接访问：`http://localhost:8080`。
- 前端开发环境：在表中路径前加 `/api`，由 Vite 代理并剥除该前缀。
- 除特别说明外，请求和响应使用 `application/json`；上传接口使用 `multipart/form-data`。

### 1.2 统一响应

成功：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

失败：

```json
{
  "code": 400,
  "message": "错误说明",
  "data": null
}
```

`GET /` 是唯一返回纯文本而非 `Result` 的现有 Controller 接口。拦截器 401 也直接写同形 JSON。

### 1.3 认证与权限标记

| 标记 | 含义 |
|---|---|
| 公开 | 无需 Authorization |
| 登录 | 需要 `Authorization: Bearer <token>`，FARMER 或 ADMIN 均可，除非另有业务限制 |
| ADMIN | 先验证 JWT，再由 Service 查询数据库并确认 `users.role=ADMIN` |

JWT 有效期为 7 天，payload 业务身份仅使用 `userId` claim。

### 1.4 常见 HTTP 状态

| 状态 | 典型场景 |
|---|---|
| 200 | 查询、创建、更新、删除或审核成功；项目没有用 201/204 区分 |
| 400 | DTO 校验失败、业务输入无效、分类无效、拒绝原因缺失、图片格式不支持 |
| 401 | 未携带/错误 token、登录凭据错误 |
| 403 | 已登录但不是 ADMIN |
| 404 | 用户、商品、申请、新闻、分类或图集不存在 |
| 409 | 库存不足、重复审核、唯一标识冲突、存在关联历史而禁止删除 |
| 413 | 图片超过 5 MiB；multipart 请求超限也可能由容器返回 |
| 500 | 未预期服务器异常，客户端只收到“服务器内部错误” |

## 2. 系统与用户认证

来源：[HelloController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/HelloController.java)、[UserController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/UserController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/` | 登录 | 无 | 纯文本“椒点系统欢迎你！”，非 Result |
| POST | `/auth/register` | 公开 | `{username,password}` | 新建 User；角色 FARMER，不返回密码 |
| POST | `/auth/login` | 公开 | `{username,password}` | `{token,user}` |
| GET | `/me` | 登录 | 无 | 当前 token 对应用户 ID（数字） |

注册用户名 3～50 字符，密码 8～72 字符且最多 72 UTF-8 字节。登录失败不区分用户不存在和密码错误。

登录示例：

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "farmer01",
  "password": "your-password"
}
```

## 3. 用户与个人资料

来源：[UserController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/UserController.java)、[UserService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/UserService.java)。

| 方法 | 后端路径 | 权限 | 请求体/参数 | data 返回 |
|---|---|---|---|---|
| GET | `/users` | ADMIN | 无 | 全部用户数组 |
| GET | `/users/{id}` | ADMIN | 路径用户 ID | 指定 User；不存在 404 |
| PUT | `/users/{id}` | ADMIN | ProfileRequest | 更新后的 User；仅非 null 的 name/phone/address 被修改 |
| DELETE | `/users/{id}` | ADMIN | 路径用户 ID | 删除行数；关联业务可能由数据库约束阻止 |
| PUT | `/users/me` | 登录 | ProfileRequest | 当前用户更新后的资料 |
| GET | `/me` | 登录 | 无 | 当前用户 ID |

`ProfileRequest`：

```json
{
  "name": "张三",
  "phone": "13800000000",
  "address": "某合作社"
}
```

电话允许空字符串，或 7～20 位数字及 `+ ( ) - 空格` 组合。个人资料接口不能修改 role、username、password 或 leader。

## 4. 农资目录与管理

来源：[ProductController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ProductController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/products` | 公开 | 无 | 全部 Product 数组 |
| GET | `/products/{id}` | 公开 | 数字 ID | Product；不存在 404 |
| POST | `/products` | ADMIN | ProductRequest | 新建 Product |
| PUT | `/products/{id}` | ADMIN | ProductRequest | 更新后的 Product；**stock 不更新** |
| DELETE | `/products/{id}` | ADMIN | 数字 ID | 删除行数；有预定或价格历史返回 409 |
| POST | `/products/images` | ADMIN | multipart，字段 `file` | catalog 图片 URL 字符串 |

`ProductRequest`：

```json
{
  "name": "复合肥",
  "category": "化肥",
  "unit": "袋",
  "price": 128.00,
  "stock": 100,
  "description": "产品说明",
  "image": "/api/uploads/catalog/example.png"
}
```

- price：非负，最多 8 位整数和 2 位小数。
- stock：非负整数；创建时必填，更新时虽需通过 DTO 校验但被忽略。
- 上传支持 PNG/JPG/GIF/WebP，单张最多 5 MiB，按文件内容识别格式。
- 该图片接口也被农具、农产品分类和图集页面复用。

## 5. 农资预定

来源：[ReservationController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ReservationController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| POST | `/reservations` | 登录 | `{productId,quantity}` | 新建 Reservation，状态 PENDING |
| GET | `/reservations/mine` | 登录 | 无 | 当前用户 ReservationVO 数组 |
| GET | `/reservations/pending` | ADMIN | 无 | 全部待审 ReservationVO 数组，含用户和农资名称 |
| PUT | `/reservations/{id}/review` | ADMIN | ReviewRequest | 更新后的 Reservation |

创建预定：

```json
{
  "productId": 1,
  "quantity": 2
}
```

审核：

```json
{
  "status": "REJECTED",
  "comment": "当前库存需要调整"
}
```

- 创建成功即暂占库存；数量必须为正整数。
- 审核只允许 APPROVED/REJECTED，且只能审 PENDING。
- REJECTED 的 comment trim 后不能为空；APPROVED 可带可选意见。
- 拒绝成功回补库存；通过不再次变更库存。
- `ReservationVO` 列表包含 id、productName、quantity、status、createTime、reviewComment、reviewTime；待审列表另有 userName。

## 6. 农具目录与租借

来源：[ToolController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ToolController.java)、[RentalController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/RentalController.java)。

### 6.1 农具管理

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/tools` | 公开 | 无 | 全部 Tool 数组 |
| GET | `/tools/{id}` | 公开 | 数字 ID | Tool；不存在 404 |
| POST | `/tools` | ADMIN | ToolRequest | 新建 Tool |
| PUT | `/tools/{id}` | ADMIN | ToolRequest | 更新后的 Tool，包含直接修改 stock |
| DELETE | `/tools/{id}` | ADMIN | 数字 ID | 删除行数；有租借历史返回 409 |

`ToolRequest` 无 category：

```json
{
  "name": "拖拉机",
  "unit": "台",
  "price": 200.00,
  "stock": 3,
  "description": "大型耕地拖拉机",
  "image": null
}
```

农具图片复用 `POST /products/images`。

### 6.2 租借申请与审核

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| POST | `/rentals` | 登录 | RentalRequest | 新建 Rental，状态 PENDING |
| GET | `/rentals/mine` | 登录 | 无 | 当前用户 RentalVO 数组 |
| GET | `/rentals/pending` | ADMIN | 无 | 全部待审 RentalVO 数组 |
| PUT | `/rentals/{id}/review` | ADMIN | ReviewRequest | 更新后的 Rental |

`RentalRequest` 示例（前端本地日期时间格式）：

```json
{
  "toolId": 1,
  "quantity": 1,
  "startTime": "2026-12-28T08:00:00",
  "endTime": "2026-12-28T18:00:00"
}
```

- endTime 必须晚于 startTime。
- 系统按重叠租期汇总 PENDING/APPROVED 数量，库存不足返回 409。
- 审核规则与预定相同；拒绝后该申请不再占用时段库存。
- `RentalVO` 含 toolName、起止时间、数量、状态与审核信息；待审列表另含 userName。

## 7. 新闻通知

来源：[NotificationController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/NotificationController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/notifications` | 公开 | 可选 query `category=COMPANY\|INDUSTRY` | 新闻数组，按 createTime 倒序；无分类参数返回全部 |
| POST | `/notifications` | ADMIN | NotificationRequest | 新建 Notification，服务端设置 createTime |
| PUT | `/notifications/{id}` | ADMIN | NotificationRequest | 更新后的 Notification |
| DELETE | `/notifications/{id}` | ADMIN | 数字 ID | 删除行数 |
| POST | `/notifications/images` | ADMIN | multipart，字段 `file` | news 图片 URL 字符串 |

请求体：

```json
{
  "title": "本周农资服务安排",
  "content": "正文可包含 ![图片](/api/uploads/news/example.png) 和 [链接](https://example.com)。",
  "category": "COMPANY",
  "link": null
}
```

分类只接受 COMPANY（合作社通知）和 INDUSTRY（行业新闻）。没有新闻详情单独 GET 接口，分类页从列表数据渲染全部正文。

## 8. 农产品分类

来源：[ProduceCategoryController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/ProduceCategoryController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/produce-categories` | 公开 | 无 | 全部分类，按 id 升序 |
| GET | `/produce-categories/{slug}` | 公开 | slug | 单个 ProduceCategory；不存在 404 |
| POST | `/produce-categories` | ADMIN | ProduceCategoryRequest | 新建分类 |
| PUT | `/produce-categories/{id}` | ADMIN | ProduceCategoryRequest | 更新后的分类 |
| DELETE | `/produce-categories/{id}` | ADMIN | 数字 ID | 删除行数 |

请求体：

```json
{
  "slug": "xiaomi-la",
  "name": "小米辣",
  "image": "/images/produce/xiaomi-la.jpg",
  "description": "品类介绍"
}
```

slug 只允许小写字母、数字和连字符，且不能以连字符开头/结尾或出现连续连字符；重复 slug 返回 409。

## 9. 首页图集

来源：[GalleryPhotoController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/GalleryPhotoController.java)。

| 方法 | 后端路径 | 权限 | 请求 | data 返回 |
|---|---|---|---|---|
| GET | `/gallery-photos` | 公开 | 无 | 图集数组，按 id 倒序 |
| POST | `/gallery-photos` | ADMIN | GalleryPhotoRequest | 新建照片 |
| PUT | `/gallery-photos/{id}` | ADMIN | GalleryPhotoRequest | 更新后的照片 |
| DELETE | `/gallery-photos/{id}` | ADMIN | 数字 ID | 删除行数 |

请求体：

```json
{
  "title": "田间生机",
  "image": "/images/produce/xiaomi-la.jpg",
  "description": "红绿相间的辣椒在枝叶间生长。"
}
```

上传本地图集图片使用 `POST /products/images`，再把返回 URL 写入图集请求。删除记录不会删除上传的物理文件。

## 10. 管理员农户与业务汇总

来源：[AdminManagementController.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/controller/AdminManagementController.java)。

| 方法 | 后端路径 | 权限 | data 返回 |
|---|---|---|---|
| GET | `/admin/farmers` | ADMIN | FARMER 用户数组，按 id 升序 |
| GET | `/admin/farmers/{farmerId}/transactions` | ADMIN | `{farmer,transactions}`；目标不是有效农户时 404 |
| GET | `/admin/transactions` | ADMIN | 全社已审核 FarmerTransactionVO 数组 |

- 单农户 transactions 包含全部 PENDING/APPROVED/REJECTED 预定与租借。
- 全社 transactions 只包含 APPROVED/REJECTED。
- 两种业务通过 `recordType` 区分：“农资购买”和“农具租借”。
- 农资记录的 startTime/endTime 为 null；农具记录包含实际租期。

## 11. 上传静态资源

| 方法 | 后端路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/uploads/news/{filename}` | 公开 | 新闻图片，HTTP 缓存 3600 秒 |
| GET | `/uploads/catalog/{filename}` | 公开 | 农资、农具、分类、图集图片，HTTP 缓存 3600 秒 |

上传服务返回带 `/api` 的 URL，例如 `/api/uploads/catalog/<uuid>.png`。直接访问后端时应去掉 `/api`；通过前端开发代理或生产反向代理时保留 `/api`。

## 12. 前后端路径速查

| 前端 axios 调用 | Vite/代理转发后的后端路径 |
|---|---|
| `/api/auth/login` | `/auth/login` |
| `/api/products/1` | `/products/1` |
| `/api/reservations` | `/reservations` |
| `/api/tools/1` | `/tools/1` |
| `/api/rentals` | `/rentals` |
| `/api/notifications?category=COMPANY` | `/notifications?category=COMPANY` |
| `/api/produce-categories/xiaomi-la` | `/produce-categories/xiaomi-la` |
| `/api/gallery-photos` | `/gallery-photos` |
| `/api/admin/transactions` | `/admin/transactions` |
| `/api/uploads/catalog/a.png` | `/uploads/catalog/a.png` |
