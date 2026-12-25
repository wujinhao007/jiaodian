# 椒点 —— 农业合作社线上平台

一个前后端分离的农业合作社业务对接平台：农户线上提交**农资预定**、**农具租借**申请，合作社管理员统一**审核订单**、**上架农资/农具**、**发布通知**，替代传统微信群对接，让业务流程清晰可管。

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
- 角色权限：管理员（ADMIN）、农户（FARMER）；审核、上架、发布通知仅管理员可用
- 农资预定：农户提交预定并暂占库存 → 管理员审核（拒绝需填写原因，库存随后释放）→ 农户查看结果
- 农具租借：农户提交租借（含借出/归还时间）→ 管理员审核
- 消息通知：管理员发布、登录用户查看
- 前端五大入口：通知中心、农资中心、农具中心、个人中心、管理后台（仅管理员可见）

## 快速启动

### 1. 准备数据库

本地安装 MySQL，然后执行初始化脚本：

```bash
mysql -u root -p < sql/init.sql
```

脚本会创建 `jiaodian` 库、全部数据表，并插入农资/农具的测试数据。

已有数据库升级时，按顺序执行 `sql/migrations/001_add_product_stock.sql` 与
`sql/migrations/002_add_review_metadata.sql`。库存迁移后请先核对并设置真实库存，再接受新的预定。

### 2. 启动后端

- 用 IDEA 打开 `jiaodian` 目录，等待 Maven 依赖加载完成；
- 在运行环境配置 `DB_USERNAME`、`DB_PASSWORD`，并设置至少 32 个 UTF-8 字节的随机 `JIAODIAN_JWT_SECRET`；JWT 密钥不应提交到仓库；
- 更换 JWT 密钥会使已签发的令牌失效；部署时应通过 IDE/服务运行环境注入这些变量，切勿写入版本库。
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
| POST | /reservations | 提交农资预定 | 登录 |
| GET | /reservations/mine | 我的预定 | 登录 |
| GET | /reservations/pending | 待审核预定列表 | 管理员 |
| PUT | /reservations/{id}/review | 审核预定 | 管理员 |
| GET | /tools | 农具列表 | 公开 |
| POST | /rentals | 提交农具租借 | 登录 |
| GET | /rentals/pending | 待审核租借列表 | 管理员 |
| PUT | /rentals/{id}/review | 审核租借 | 管理员 |
| GET | /notifications | 通知列表 | 公开 |
| POST | /notifications | 发布通知 | 管理员 |

> 除注册/登录及农资、农具、通知的 GET 只读目录外，其他接口需携带请求头 `Authorization: Bearer <token>`。农资预定提交时暂占库存，审核拒绝时释放。
