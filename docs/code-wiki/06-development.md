# 06 · 开发、运行、测试与部署指南

[返回 Wiki 首页](README.md)

## 1. 环境要求

| 软件 | 要求 / 建议 | 用途 |
|---|---|---|
| JDK | Java 17 | 编译和运行 Spring Boot；`pom.xml` 指定 `java.version=17` |
| Maven | 无需单独安装，优先使用仓库 Maven Wrapper | `jiaodian/mvnw` 与 `mvnw.cmd` |
| Node.js | 建议 Node.js 22；根 README 记录的开发版本为 22.23.4 | 安装依赖和运行 Vite 8 |
| npm | 随 Node.js 提供 | 使用 `package-lock.json` 锁定依赖 |
| MySQL | 可执行 `init.sql` 的 MySQL 服务 | 默认连接 localhost:3306，数据库 jiaodian |

操作系统可使用 Windows、macOS 或 Linux；以下同时给出 PowerShell 和常见 shell 的关键差异。

## 2. 配置项

后端配置位于 [application.properties](../../jiaodian/src/main/resources/application.properties)。

| 配置 / 环境变量 | 当前默认或解析规则 | 说明 |
|---|---|---|
| `DB_USERNAME` | 配置文件存在本地开发回退值 | 设置为目标 MySQL 用户 |
| `DB_PASSWORD` | 配置文件存在本地开发回退值 | 设置为对应密码；Wiki 不复述本地密码 |
| `JIAODIAN_JWT_SECRET` | 配置文件存在本地回退值 | 生产必须换成独立随机值；解析后的密钥至少 32 个 UTF-8 字节，否则 `JwtUtil` 拒绝启动 |
| `JIAODIAN_UPLOAD_DIR` | `uploads` | 相对路径按后端进程工作目录转为绝对路径；包含 news/catalog 子目录 |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/jiaodian?...` | 非本地数据库可用 Spring 标准环境变量 `SPRING_DATASOURCE_URL` 覆盖 |
| `SERVER_PORT` | Spring Boot 默认 8080 | 需要修改端口时使用标准环境变量 |
| multipart 限制 | 单文件 5 MB，请求 6 MB | 与图片服务的 5 MiB 检查配合 |

> **实现与根 README 的差异**：根 README 写明数据库密码和 JWT 密钥“不提供默认值”，但当前 `application.properties` 实际仍含本地开发回退值。运行行为以配置文件和代码为准。部署时不要依赖这些回退值，应显式注入环境变量并妥善保密。

JWT 密钥变更会使所有旧 token 失效；更换后用户需要重新登录。

## 3. 初始化数据库

### 3.1 全新环境

在仓库根目录执行：

```bash
mysql -u root -p < sql/init.sql
```

Windows PowerShell 5 不支持上述 `<` 输入重定向，可使用：

```powershell
cmd /c "mysql -u root -p < sql\init.sql"
```

脚本创建 `jiaodian` 数据库、全部表和示例农资/农具/图集。全新环境使用 init.sql 后，不需要再执行 migrations。

重复执行完整 init.sql 可能重复插入示例记录，详见 [04-database.md](04-database.md#5-初始化数据)。

### 3.2 已有旧数据库

先备份数据库，再按以下顺序逐个执行：

```text
001_add_product_stock.sql
002_add_review_metadata.sql
003_add_news_category.sql
004_widen_product_prices.sql
005_add_produce_categories.sql
006_remove_default_produce_categories.sql
007_add_gallery_photos.sql
```

脚本位于 [sql/migrations](../../sql/migrations)。001 库存迁移后，历史 products.stock 为 0，必须结合实际库存和已有 PENDING/APPROVED 预定校正后再开放申请。

## 4. 本地开发启动

### 4.1 启动后端

在 `jiaodian` 目录打开终端。

PowerShell 示例：

```powershell
$env:DB_USERNAME="你的数据库用户"
$env:DB_PASSWORD="你的数据库密码"
$env:JIAODIAN_JWT_SECRET="替换为至少32个UTF-8字节的独立随机密钥"
.\mvnw.cmd spring-boot:run
```

macOS / Linux 示例：

```bash
export DB_USERNAME="你的数据库用户"
export DB_PASSWORD="你的数据库密码"
export JIAODIAN_JWT_SECRET="替换为至少32个UTF-8字节的独立随机密钥"
./mvnw spring-boot:run
```

也可以在 IDEA 中导入 `jiaodian` 目录，配置相同环境变量后运行 [JiaodianApplication.java](../../jiaodian/src/main/java/com/jiaodian/jiaodian/JiaodianApplication.java)。

启动成功标志为日志出现 `Started JiaodianApplication`，默认端口 8080。可用公开接口检查：

```text
GET http://localhost:8080/products
```

### 4.2 启动前端

另开终端，在 `jiaodian-web` 目录执行：

```bash
npm ci
npm run dev
```

没有使用 lockfile 的特殊场景也可使用 `npm install`，但团队协作和 CI 推荐 `npm ci`。

浏览器访问：

```text
http://localhost:5173
```

Vite 将 `/api/*` 转发到 `http://localhost:8080/*`，因此开发环境通常不需要额外配置 CORS。

### 4.3 创建管理员

系统公开注册只创建 FARMER。创建首个管理员：

1. 在 `/register` 注册账号。
2. 在数据库执行以下语句，将占位名替换为实际账号：

```sql
USE jiaodian;
UPDATE users SET role = 'ADMIN' WHERE username = '你的账号';
```

3. 重新登录，个人中心会出现管理员功能。

生产环境应限制能直接修改角色的数据库账号，并避免在文档或脚本中保存真实管理员密码。

## 5. 测试与验证

### 5.1 后端自动化测试

在 `jiaodian` 目录执行：

```powershell
.\mvnw.cmd test
```

或：

```bash
./mvnw test
```

测试范围包括：

- 用户注册登录、资料和管理员权限。
- 农资 CRUD 与库存保护。
- 预定创建、库存不足、重复审核、拒绝回补。
- 农具与时段租借。
- 新闻、分类、图集和图片存储。
- Controller 参数校验、JWT 拦截器和 Spring 上下文加载。

大部分 Service/Controller 测试使用 Mockito 和独立 MVC，不依赖完整业务数据库；`JiaodianApplicationTests` 会加载 Spring 上下文，因此本机测试环境仍需满足该上下文的数据源等配置要求。

### 5.2 前端构建验证

在 `jiaodian-web` 目录执行：

```bash
npm run build
```

当前 `package.json` 没有 `test`、`lint` 或类型检查脚本；`npm run build` 是仓库提供的主要前端自动验证方式。

### 5.3 建议的人工冒烟路径

| 场景 | 验证点 |
|---|---|
| 公开浏览 | 未登录可访问农资、农具、新闻、产品分类和图集 |
| 注册登录 | 新账号为 FARMER；密码错误返回 401；登录后保存 token |
| 农资预定 | 提交后库存减少，记录为 PENDING；拒绝后库存恢复；通过不重复扣减 |
| 农具租借 | 重叠时段受库存限制，首尾相接不冲突；拒绝后释放时段占用 |
| 管理员权限 | FARMER 直接调用管理 API 仍返回 403 |
| 内容管理 | 新闻图片可上传并在分类页显示；分类变更后顶部导航同步 |
| 会话过期 | 非认证请求 401 后清理本地会话，受保护页面回登录并可回跳 |

## 6. 构建与运行产物

### 6.1 后端可执行 JAR

在 `jiaodian` 目录：

```powershell
.\mvnw.cmd clean package
java -jar target\jiaodian-0.0.1-SNAPSHOT.jar
```

跨平台命令：

```bash
./mvnw clean package
java -jar target/jiaodian-0.0.1-SNAPSHOT.jar
```

启动 JAR 前仍需提供数据库和 JWT 配置。若使用相对 `JIAODIAN_UPLOAD_DIR=uploads`，上传位置取决于 `java -jar` 的工作目录；生产建议使用明确、持久的绝对目录。

### 6.2 前端静态产物

在 `jiaodian-web` 目录：

```bash
npm ci
npm run build
npm run preview
```

- `npm run build` 输出到 `dist/`。
- `npm run preview` 仅用于本地预览构建产物，不是生产服务器。
- 生产应将 `dist/` 交给 Nginx、静态 Web 服务器或其他托管服务。

## 7. 生产部署要点

### 7.1 反向代理必须保持 API 契约

后端 Controller 不知道 `/api` 前缀。若前端与后端通过同一域名提供服务，代理应同时满足：

1. `/api/...` 转发到后端并去掉 `/api`。
2. 前端非文件路径回退到 `index.html`，支持 Vue HTML5 history 路由。
3. multipart 请求体限制不小于后端配置。
4. 后端能读取持久化上传目录，静态映射可访问同一目录。

Nginx 结构示例：

```nginx
location /api/ {
    client_max_body_size 6m;
    proxy_pass http://127.0.0.1:8080/;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-Proto $scheme;
}

location / {
    try_files $uri $uri/ /index.html;
}
```

`proxy_pass` 末尾 `/` 会把 `/api/products` 转为后端 `/products`。实际部署还应按环境补充 HTTPS、安全响应头和日志配置。

### 7.2 文件存储与多实例

当前上传保存在应用本地磁盘：

- 单实例部署需将 `JIAODIAN_UPLOAD_DIR` 指向持久卷，并纳入备份。
- 多实例或多副本部署不能依赖各实例独立磁盘，否则图片 URL 可能只在写入实例有效；应使用共享文件系统或改造为对象存储。
- 删除数据库内容记录不会删除物理图片，长期运行需要制定孤儿文件清理策略。

### 7.3 配置与会话安全

- 使用独立数据库账号、随机 JWT 密钥，不提交真实环境变量。
- 数据库密码和 JWT 密钥变更应有发布与回滚方案；JWT 变更会强制所有用户重新登录。
- 前端 token 保存在 localStorage，部署必须启用 HTTPS，并持续避免向页面注入不可信 HTML/脚本。
- 后端没有独立 CORS 配置，前后端不同源部署时需额外配置跨域，推荐优先使用同源反向代理。

## 8. 常见问题定位

| 现象 | 优先检查 |
|---|---|
| 后端启动时报 JWT secret 长度错误 | 最终解析后的 `jiaodian.jwt.secret` 是否至少 32 个 UTF-8 字节；环境变量是否被意外置空 |
| 后端启动数据库连接失败 | MySQL 是否启动、jiaodian 库是否存在、URL/账号/密码是否正确 |
| 前端页面可开但 API 全部失败 | 后端是否在 8080；Vite 代理是否运行；请求是否使用 `/api` 前缀 |
| 登录后立即 401 | token 是否保存；Authorization 是否为 Bearer；密钥是否在重启后改变；token 是否超过 7 天 |
| 页面能看到管理员菜单但 API 403 | localStorage 不是授权依据；检查数据库中该用户 role 是否仍为 ADMIN |
| 图片上传成功但无法显示 | 是否通过带 `/api` 的返回 URL 访问；代理是否去前缀；upload-dir 是否持久且可读 |
| 生产刷新子页面 404 | 静态服务器是否配置 history 路由回退到 index.html |
| 旧库预定全部提示无库存 | 001 迁移后的 stock 默认 0，需先校正真实库存 |
| 修改农资库存没有生效 | 当前设计故意忽略更新请求中的 stock，应通过库存业务流程调整，不是前端表单问题 |

## 9. 新功能扩展指引

### 9.1 新增一个后端业务模块

推荐沿用现有纵向分层：

1. 在 SQL 中新增表/列和对应迁移脚本。
2. 在 `entity` 添加 `@TableName` 实体。
3. 在 `mapper` 继承 `BaseMapper`，只为特殊查询添加注解 SQL。
4. 在 `dto` 定义客户端输入与 Bean Validation，避免直接暴露实体写字段。
5. 在 `service` 实现权限、业务和事务；跨表写入必须明确回滚边界。
6. 在 `controller` 添加 HTTP 映射并返回 `Result`。
7. 若路径需要公开 GET，同步修改 `JwtInterceptor.isPublicRead`；否则默认需要登录。
8. 增加 Service/Controller 测试，并更新 API 和数据库 Wiki。

### 9.2 新增前端页面

1. 在 `views` 创建页面，按需复用 `richContent` 或 `HeroCarousel`。
2. 在 [router/index.js](../../jiaodian-web/src/router/index.js) 注册路径及权限 meta。
3. 在 `App.vue` 或 `Profile.vue` 增加导航入口。
4. 使用 `/api` 前缀调用后端，依赖 axios 拦截器统一携带 token。
5. 处理 loading、empty、error、submitting 状态。
6. 若是公开页面，确认后端公开 GET 白名单；若是管理页面，同时实现后端 Service 角色校验。
7. 执行 `npm run build` 和后端相关测试。

## 10. 修改时最容易遗漏的契约

- 后端路径没有 `/api`，前端路径有 `/api`。
- JWT 拦截器负责“登录”，Service 负责“管理员”。
- 农资 stock 与农具 stock 的语义和更新方式不同。
- `products.category` 与 `produce_categories` 不是同一分类体系。
- 所有列表当前基本为全量返回，新增字段时注意 VO 和前端展示同步。
- 图片记录与物理文件是两份状态，删除数据库行不会删除文件。
- 新公开 GET 路径必须显式加入拦截器白名单；新前端管理路由必须同时配置 meta 和后端权限。
