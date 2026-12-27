# 椒点项目 Code Wiki

> 本文档基于当前工作区源码、配置和 SQL 脚本静态分析生成。描述以实际代码为准；根目录 README 与实现存在差异时，会在相应章节明确标注。

## 1. 项目概述

**椒点**是一个前后端分离的农业合作社线上服务平台，面向两类用户：

- **农户（FARMER）**：注册登录、维护个人资料、浏览农资与农具、提交农资预定和农具租借申请、查询审核进度。
- **管理员（ADMIN）**：维护农资和农具、审核预定与租借、管理农户业务记录、发布新闻通知、维护农产品分类和首页图集。

平台将原本依赖线下或群聊的沟通流程转化为“目录浏览 → 在线申请 → 管理员审核 → 结果查询”的可追踪流程。

## 2. 文档导航

| 文档 | 内容 | 适合读者 |
|---|---|---|
| [01-architecture.md](01-architecture.md) | 总体架构、模块边界、核心调用链、鉴权与依赖关系 | 架构师、首次接触项目的开发者 |
| [02-backend.md](02-backend.md) | 后端分层、关键类与函数、业务规则、DTO/VO、Mapper | 后端开发者 |
| [03-frontend.md](03-frontend.md) | 前端入口、完整路由、页面职责、状态与 API 调用 | 前端开发者 |
| [04-database.md](04-database.md) | 数据表、字段、关系、状态、初始化与迁移脚本 | 后端开发者、DBA |
| [05-api.md](05-api.md) | 完整 REST API、权限、请求体、响应与错误约定 | 前后端开发者、测试人员 |
| [06-development.md](06-development.md) | 环境准备、运行、测试、构建、部署和扩展指南 | 开发、测试与运维人员 |

## 3. 技术栈

| 层级 | 技术与版本 | 依据 |
|---|---|---|
| 后端语言 | Java 17 | [pom.xml](../../jiaodian/pom.xml) |
| 后端框架 | Spring Boot 4.2.0、Spring MVC、Jakarta Validation | [pom.xml](../../jiaodian/pom.xml) |
| ORM / 数据访问 | MyBatis-Plus 3.5.19，注解 SQL + `BaseMapper` | [pom.xml](../../jiaodian/pom.xml)、[mapper](../../jiaodian/src/main/java/com/jiaodian/jiaodian/mapper) |
| 数据库 | MySQL，默认库名 `jiaodian`，字符集 `utf8mb4` | [application.properties](../../jiaodian/src/main/resources/application.properties)、[init.sql](../../sql/init.sql) |
| 认证与密码 | Auth0 `java-jwt` 4.4.0、HMAC256 JWT、BCrypt | [JwtUtil.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/util/JwtUtil.java)、[UserService.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/service/UserService.java) |
| 前端 | Vue 3.5、Vue Router 4.6、axios 1.23 | [package.json](../../jiaodian-web/package.json) |
| 前端构建 | Vite 8.4、`@vitejs/plugin-vue` | [package.json](../../jiaodian-web/package.json)、[vite.config.js](../../jiaodian-web/vite.config.js) |
| 其他 | Lombok、JUnit/Mockito（后端测试） | [pom.xml](../../jiaodian/pom.xml)、[src/test](../../jiaodian/src/test/java/com/jiaodian/jiaodian) |

> 项目没有使用完整 Spring Security 过滤器链；`spring-security-crypto` 仅提供 BCrypt。前端也没有 Vuex/Pinia，会话数据保存在 `localStorage`，页面数据由各组件自行管理。

## 4. 仓库结构

```text
System/
├── jiaodian/                       # Spring Boot 后端
│   ├── pom.xml                     # Maven 依赖与 Java 版本
│   ├── mvnw / mvnw.cmd             # Maven Wrapper
│   └── src/
│       ├── main/
│       │   ├── java/com/jiaodian/jiaodian/
│       │   │   ├── common/         # Result、业务异常、全局异常处理
│       │   │   ├── config/         # JWT 拦截器、MVC 与静态资源配置
│       │   │   ├── controller/     # REST API 入口
│       │   │   ├── dto/            # 请求模型与参数校验
│       │   │   ├── entity/         # MyBatis-Plus 数据表实体
│       │   │   ├── mapper/         # BaseMapper 与自定义 SQL
│       │   │   ├── service/        # 业务规则、权限、事务、文件存储
│       │   │   ├── util/           # JWT 创建与验证
│       │   │   ├── vo/             # 联表查询和登录响应模型
│       │   │   └── JiaodianApplication.java
│       │   └── resources/application.properties
│       └── test/java/              # Service、Controller、拦截器与上下文测试
├── jiaodian-web/                   # Vue 3 前端
│   ├── public/                     # 原样发布的图片与图标
│   ├── src/
│   │   ├── assets/                 # 构建工具处理的静态资源
│   │   ├── components/             # 可复用轮播组件
│   │   ├── config/                 # 首页 Banner、新闻分类配置
│   │   ├── router/                 # 路由与前端权限守卫
│   │   ├── utils/                  # 富文本解析、资源 URL 校验
│   │   ├── views/                  # 业务页面
│   │   ├── App.vue                 # 全局导航与页面壳
│   │   ├── main.js                 # Vue/axios 启动入口
│   │   └── style.css               # 全局样式
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── sql/
│   ├── init.sql                    # 新环境建库、建表和示例数据
│   └── migrations/                 # 001～007 顺序升级脚本
└── docs/code-wiki/                 # 本套文档
```

`node_modules/`、`dist/`、`target/` 和运行期 `uploads/` 属于依赖、构建或运行产物，不应作为源码架构的一部分阅读。

## 5. 总体架构速览

```mermaid
flowchart LR
    U[浏览器用户] --> V[Vue 3 SPA\nVite 开发服务器]
    V -->|/api/* + Bearer JWT| P[开发代理或生产反向代理]
    P --> C[Spring MVC Controller]
    C --> S[Service 业务与权限]
    S --> M[MyBatis-Plus Mapper]
    M --> D[(MySQL jiaodian)]
    C -.前置鉴权.-> J[JwtInterceptor / JwtUtil]
    S --> F[ImageStorageService]
    F --> L[(本地 uploads/news 与 uploads/catalog)]
```

前后端通过 `Result<T>` 统一 JSON 结构通信。开发环境中，浏览器请求 `/api/...`，Vite 将请求转发到 `localhost:8080` 并移除 `/api` 前缀；因此后端 Controller 的路径本身不包含 `/api`。

## 6. 核心业务一览

| 领域 | 主要规则 | 详细说明 |
|---|---|---|
| 用户与权限 | 注册角色固定为 FARMER；JWT 只保存用户 ID；管理员权限在 Service 中实时查询数据库角色 | [后端 Wiki](02-backend.md#3-用户与认证) |
| 农资预定 | 提交即扣减库存并进入 PENDING；审核通过不重复扣减；拒绝时回补库存 | [架构调用链](01-architecture.md#51-农资预定与审核) |
| 农具租借 | 按租借时间重叠计算 PENDING/APPROVED 占用量；不直接扣减 `tools.stock` | [架构调用链](01-architecture.md#52-农具租借与审核) |
| 新闻通知 | COMPANY / INDUSTRY 两类；公开列表；管理员发布、修改、删除和上传正文图片 | [API Wiki](05-api.md#7-新闻通知) |
| 农产品分类 | 与“农资分类”是两套独立数据；分类通过 slug 公开访问，由管理员维护 | [数据库 Wiki](04-database.md) |
| 首页图集 | 公开读取、管理员维护；上传图片复用 catalog 图片接口 | [前端 Wiki](03-frontend.md) |

## 7. 推荐阅读顺序

1. 从 [总体架构](01-architecture.md) 理解请求方向、模块边界与库存模型。
2. 阅读 [JiaodianApplication.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/JiaodianApplication.java)、[WebConfig.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/WebConfig.java) 和 [JwtInterceptor.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/config/JwtInterceptor.java)。
3. 选择一个业务纵向阅读，例如 `ProductDetail.vue → ReservationController → ReservationService → ReservationMapper/ProductMapper → reservations/products`。
4. 通过 [API 清单](05-api.md) 和 [数据库字典](04-database.md) 核对字段及权限。
5. 按 [开发运行指南](06-development.md) 启动环境并执行测试。
