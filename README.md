# 融销通 · 基于数字经济的农产品融销一体平台

> 课程项目代码，依据 7 份项目文档（可行性研究报告、项目计划书、项目日程计划、
> 软件需求规格说明书、概要设计说明书、详细设计报告、数据库设计说明书）1:1 落地生成。
> 当前交付为**前后端全部功能已实现、可编译、可启动、可演示的完整版本**：
> 20 张表、20 个 Mapper、全部业务 Service 与 23 个前端页面均已落地，后端无 `501 NOT_IMPLEMENTED` 残留。

## 〇、项目简介

本项目为基于数字经济的农产品融销一体平台研发。平台面向农户、消费者、金融审核员、平台管理员，实现农产品线上购销、订单管理、农产品溯源、供应链融资申请与信用审核、产销数据可视化等功能，将农产品交易与农业信贷服务融合，打造融销一体化服务系统。

> 安全提示：配置文件中的 `root/root`、示例 JWT 密钥均为**本地开发默认值**，已支持环境变量覆盖。正式部署请设置 `MYSQL_USER`、`MYSQL_PASSWORD`、`REDIS_PASSWORD`、`JWT_SECRET`，切勿把真实口令提交到公开仓库。

## 一、技术选型（与《概要设计说明书》2.2 一致）

| 层次 | 选型 | 版本 |
| --- | --- | --- |
| 后端 | Java + Spring Boot + MyBatis | Java 8+ / Spring Boot 2.7.18 / MyBatis 3.5 |
| 数据库 / 缓存 | MySQL 8.0 + Redis 6.0+ | utf8mb4 / InnoDB |
| 鉴权 | JWT + RBAC + BCrypt | 无状态令牌、四类角色 |
| 前端 | Vue 3 + Vue Router + Pinia + Element Plus + Vite | 前后端分离 |
| 构建 / 部署 | Maven + Nginx | `/api` 反向代理到 8080 |

## 二、目录结构

```
rongxiaotong/
├── backend/                          # Spring Boot 后端（Maven 工程）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/rongxiaotong/
│       │   ├── RongXiaoTongApplication.java   # 启动类（@MapperScan）
│       │   ├── common/               # Result / ResultCode / PageResult / 异常 / BizUtil / QueryUtil
│       │   ├── config/               # WebMvc(CORS+拦截器) / Redis / Jackson
│       │   ├── security/             # JwtUtil / JwtInterceptor / UserContext / @RequireRole
│       │   ├── enums/                # 角色与 16 类状态枚举（取值来自数据库设计说明书）
│       │   ├── entity/               # 20 张表对应的 20 个实体类
│       │   ├── dto/                  # 核心请求 DTO 与分页查询对象
│       │   ├── mapper/               # 20 个 Mapper 接口（补齐 finance_material / match_group_member / order_item / purchase_response）
│       │   ├── service/ + impl/      # 17 个服务接口与实现（全部业务已落地）
│       │   └── controller/           # 16 个业务控制器 + 1 个自检控制器（含 AnalyticsController）
│       └── resources/
│           ├── application*.yml      # 数据源 / Redis / MyBatis / JWT 配置
│           └── mapper/               # 20 个 Mapper XML（ResultMap + 基础 CRUD）
├── frontend/                         # Vue3 + Vite 前端（23 个页面全部实现，无占位页）
├── sql/
│   ├── schema.sql                    # 20 张表 + 29 个索引（按数据库设计说明书生成）
│   ├── init-data.sql                 # 基础演示数据（公告 / 知识文章）
│   └── demo-data.sql                 # 全功能演示数据（幂等，可重复执行）
├── docs/
│   └── api-list.md                   # 71 个设计接口清单（另有 10 个页面辅助接口）
└── .gitignore
```

## 三、用 IntelliJ IDEA 打开（IDEA 2023.3.4）

1. `File → Open…`，选择本目录 `rongxiaotong`（**不要只选 backend**）；
2. 弹出的 Maven 导入提示选择 **Trust Project / Import Maven Projects**，等待依赖解析完成；
3. `File → Project Structure → Project SDK` 选择 JDK 8 或 JDK 17（本机为 JDK 17，pom 按 Java 8 字节码编译）；
4. 右键 `backend/src/main/java/com/rongxiaotong/RongXiaoTongApplication.java` → Run。
   - 项目配置 `hikari.initialization-fail-timeout: -1`，**未安装 MySQL 时也能启动**，方便先查看框架结构；
   - 启动后访问 `http://localhost:8080/api/meta` 与 `/api/health` 可立即验证框架运行。

## 四、数据库与缓存（需要真实业务数据时）

```sql
CREATE DATABASE IF NOT EXISTS rongxiaotong
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE rongxiaotong;
SOURCE sql/schema.sql;       -- 20 张表 + 29 个索引
SOURCE sql/init-data.sql;    -- 基础演示数据（可选）
SOURCE sql/demo-data.sql;    -- 全功能演示数据（推荐，幂等可重复执行）
```

`sql/demo-data.sql` 会插入 6 个演示账号、3 位专家、在售商品、采购需求与报价、问答与回复、
专家预约、3 笔融资申请、商城订单/购物车、公告与知识文章，使每个页面都有可操作的数据。
脚本使用显式主键 + `INSERT IGNORE`，重复执行不会产生重复数据；
`match_group` / `audit_record` / `loan_order` / `repayment_plan` 有意留空，
便于在页面上完整演示「授信评估 → 组建联合组 → 审核决策 → 放款登记 → 生成还款计划」流程。

修改 `backend/src/main/resources/application-dev.yml` 中的数据库账号密码；
Redis 默认 `localhost:6379`，未启动时不影响主流程，仅缓存相关功能不可用。

## 五、启动与验证

### 5.1 本机快速运行（Windows 实测步骤）

启动顺序：**先建库 → 起后端（8080）→ 起前端（5173）**。

```bash
# ① 建库与初始化（只需做一次；mysql 命令不在 PATH 时写客户端完整路径）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS rongxiaotong DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p rongxiaotong < sql/schema.sql
mysql -uroot -p rongxiaotong < sql/init-data.sql    # 可选
mysql -uroot -p rongxiaotong < sql/demo-data.sql    # 推荐：全功能演示数据

# ② 后端：数据库密码通过环境变量传入，不必改配置文件（也不要提交真实口令）
export MYSQL_PASSWORD='你的MySQL密码'      # Git Bash；PowerShell 用 $env:MYSQL_PASSWORD='你的MySQL密码'
cd backend && mvn spring-boot:run         # 依赖已缓存时可加 -o 离线运行

# ③ 前端：另开一个终端
cd frontend
npm install --registry=https://registry.npmmirror.com
npm run dev
```

浏览器打开 **http://localhost:5173**，后端接口为 **http://localhost:8080/api**；Vite 已把 `/api` 代理到 8080。

| 验证点 | 预期结果 |
| --- | --- |
| `GET http://localhost:8080/api/meta` | `code:200`，返回模块数 / 20 张表 / 接口数等元信息 |
| `GET http://localhost:8080/api/health` | `code:200`，`data.status = UP` |
| `http://localhost:5173` | 登录后按角色显示菜单，23 个页面均可打开并操作 |
| `http://localhost:5173/api/meta` | 与直连 8080 结果一致（代理生效） |
| 未登录访问 `/api/user/profile` | 响应体 `code:401 请先登录`（HTTP 状态仍为 200，统一 Result 包装） |
| 用 `farmer01` 访问 `/api/admin/users` | 响应体 `code:403 当前角色无权访问该接口`（RBAC 生效） |

**用 IDEA 运行时**：右键 `RongXiaoTongApplication` → `More Run/Debug → Modify Run Configuration…` →
`Environment variables` 添加 `MYSQL_PASSWORD=你的MySQL密码`（可选 `JWT_SECRET=...`），再 Run。
全局环境变量修改后需重启 IDEA 才会被继承，因此推荐直接写在运行配置里。

> IDEA 打开的是 GitHub clone 出来的副本时，`.idea/` 里默认只有一个空根模块、Maven 从未导入，
> 直接点运行会报 `找不到或无法加载主类`。本机已在该副本的 `.idea/` 预置两套共享运行配置：
> **「融销通后端 8080（推荐·免导入）」**（Maven `spring-boot:run`，不依赖模块导入，选它点 ▶ 即可）
> 和 **「融销通后端 8080（原生）」**（原生 Spring Boot 配置，需先 `File → Reload All from Disk`
> 加载已补全的模块 iml）。改动 `.idea` 后若运行配置下拉框没刷新，执行一次 Reload 或关闭项目重开。

常见问题：

- **IDEA 报 `找不到或无法加载主类 com.rongxiaotong.RongXiaoTongApplication`**：
  运行配置指向的模块没有源码根、编译输出和依赖（Maven 未导入时 `.idea` 只有空根模块），
  Make 什么都没编译，classpath 里自然没有主类。最省事的解法是选上面「推荐·免导入」的
  Maven 运行配置；或右键 `backend/pom.xml` → `Add as Maven Project`，导入后把运行配置的
  `Use classpath of module` 换成 `rongxiaotong-backend`。本机副本的 iml 已手工补成可用状态：
  源码根 `backend/src/main/java`、输出 `backend/target/classes`、以及 64 个运行时依赖 jar
  （含 runtime scope 的 MySQL 驱动），Reload 后原生配置也能直接跑。
- **Vite 访问不到**：默认只监听 `localhost`（本机解析为 IPv6 `::1`），浏览器请用 `http://localhost:5173`；
  用 `127.0.0.1` 可能连接失败，需要时以 `npm run dev -- --host 127.0.0.1` 启动。
- **MySQL 版本不是 8.0**：`application*.yml` 的 `com.mysql.cj.jdbc.Driver` 与 8.0.33 驱动同样兼容 MySQL 9.x；
  `mysql:mysql-connector-java:8.0.33` 是重定位坐标，实际加载 `com.mysql:mysql-connector-j:8.0.33`。
- **没装 Redis / 数据库密码不对**：两者都不影响框架启动（Hikari 设了 `initialization-fail-timeout: -1`），
  但涉及查询、缓存的业务功能不可用，请按上表配置环境变量。
- **改了后端代码但页面行为没变**：运行中的 Spring Boot 进程不会自动加载新编译的 class，
  需要在 IDEA 里点一次 **Rerun / Restart**（或重新 `mvn spring-boot:run`）。
- **注册报 `Unknown column 'user_id'`**：若库中已存在旧版 `sys_user`（`id` / `role varchar` / `create_time`），
  `CREATE TABLE IF NOT EXISTS` 会跳过它。先执行 `RENAME TABLE sys_user TO sys_user_legacy`（旧数据不丢），
  再执行 `sql/schema.sql` 中该表的建表语句即可。本机已完成该迁移，旧表 5 行数据保存在 `sys_user_legacy`。

### 5.2 演示账号（执行 `sql/demo-data.sql` 后）

| 账号 | 密码 | 角色 | 能做什么 |
| --- | --- | --- | --- |
| `farmer01` | `123456` | 农户 | 融资申请 / 资料上传 / 联合组匹配、发布商品、购物车下单、店铺订单管理、采购报价、提问、预约 |
| `investor01` | `123456` | 投资方 | 融资审核与风控查看、放款登记、还款计划、放款进度 |
| `admin01` | `123456` | 管理员 | 全部功能 + 管理后台（用户 / 商品 / 融资 / 合作方 / 公告 / 运营统计 / 销售统计 / 风控查询） |
| `partner01` | `123456` | 合作方 | 发布采购需求、查看智能匹配、查看并采纳报价、商城下单 |
| `partner02` | `123456` | 合作方（待审核） | 用于演示管理后台「合作方审核」的通过 / 驳回 |
| `expert01` | `123456` | 农户（绑定专家档案） | 在专家问答中以「专家」身份回复（绑定 `expert_id=1`） |

以上账号密码统一为 `123456`（BCrypt 加盐哈希），由幂等脚本插入。
侧边栏菜单按角色显示，与后端 `@RequireRole` / `BizUtil.requireRole` 保持一致：
融资申请 / 匹配 = 农户 + 管理员；融资审核 / 放款 = 投资方 + 管理员；
采购需求发布 = 合作方 + 管理员；管理后台 = 仅管理员。

### 5.3 通用命令与响应约定

> 依赖说明：JWT 采用 JDK 原生 HmacSHA256 实现（`security/JwtUtil`），密码哈希采用 jBCrypt，
> 无额外第三方库，因此**离线也能编译**：`mvn -o -DskipTests compile`。
> 若 IDEA 在线导入时提示依赖解析失败，把 `backend/.mvn/settings.xml` 复制到 `~/.m2/settings.xml` 即可
> （该文件把中央仓库镜像为本地缓存所使用的 `aliyunmaven` 仓库 ID）。

```bash
# 后端（或用 IDEA 直接运行启动类）
cd backend
mvn spring-boot:run

# 前端（需 Node 18+）
cd frontend
npm install
npm run dev          # http://localhost:5173，/api 代理到 8080
npm run build        # 生产构建
```

- `GET /api/meta` → 返回框架版本、模块、表数量、接口数量等元信息；
- `GET /api/health` → 健康检查；
- `POST /api/auth/register`、`POST /api/auth/login` 为白名单接口；其余接口需在请求头带
  `Authorization: Bearer <JWT>`；
- 统一响应：`{ "code": 200, "message": "操作成功", "data": ..., "timestamp": ... }`；
- 分页响应 `data` 为 `{ list, total, page, size }`。

### 5.4 从本机电脑上传图片 / 资料

「发布商品」的封面图和「融资申请」的申请资料都已改成**点按钮从本地选择文件**，不再需要手填网址：

- `POST /api/upload`（`multipart/form-data`，字段名 `file`，需登录）→ 返回
  `{ url: "/api/files/xxx.png", fileName, size, contentType, isImage }`；
- `GET /api/files/{name}` 已加入拦截器白名单，`<img src>` / `<a href>` 无需令牌即可访问；
- 文件保存在后端运行目录的 `uploads/`（随机文件名 + 扩展名白名单，已在 `.gitignore` 忽略），
  单个最大 10MB，由 `application.yml` 的 `spring.servlet.multipart` 控制；
- 前端 `src/api/modules/upload.js` 封装上传；封面图支持点击选择 / 拖拽与预览，
  资料支持一次选多个文件，上传后自动调用 `POST /api/finance/{id}/materials` 保存并刷新列表；
- 原「图片 URL / 文件地址」输入框保留为可选的高级用法，仍可贴外部链接。
- 注意：`/api/files/**` 走 Vite 已有的 `/api` 代理，无需改 `vite.config.js`；
  但新增的是后端 Controller，**改完代码后需在 IDEA 里 Rerun 一次后端**才会生效。

## 六、已实现功能与交付边界

### 6.1 全部模块功能清单

| 模块 | 后端接口 | 前端页面 |
| --- | --- | --- |
| 用户与权限 | 注册 / 登录 / 登出 / 刷新令牌；资料、实名认证、改密 | 登录、注册、个人中心 |
| 商城与商品 | 商品发布 / 编辑 / 上下架、分页列表、搜索、详情 | 商城首页、商品详情、商品发布 |
| 购物车与订单 | `GET/POST/DELETE /api/cart`；下单、模拟支付、取消、接单/拒单、发货、确认收货、订单统计 | 购物车、我的订单、订单管理 |
| 融资服务 | 申请提交、资料上传、列表 / 详情 / 撤回、授信评估、联合组推荐与确认、匹配结果 | 融资申请、我的申请、匹配结果 |
| 审核与风控 | 待审列表、审核详情、风控画像、审核决策、审核记录；`/api/risk/credit`、`/api/risk/profile` | 融资审核、审核详情、管理后台风控查询 |
| 放款与还款 | 放款登记（自动生成还款计划）、进度、还款计划、待放款列表、放款订单 | 放款管理 |
| 采购需求 | 需求发布 / 浏览、智能匹配、农户报价、报价列表、采纳报价 | 采购需求、发布采购需求 |
| 农技问答 | 提问、列表、详情含回复、专家回复、追问、我的提问 | 专家问答 |
| 专家与预约 | 专家列表 / 详情、预约申请、确认 / 拒绝、预约记录 | 专家列表、预约咨询 |
| 知识中心 | 文章列表 / 分类 / 关键词 / 详情（阅读量自增）、发布 | 知识列表、文章详情 |
| 公告 | 分页列表、发布 / 编辑 / 删除（仅管理员） | 商城公告条、管理后台公告管理 |
| 管理后台与统计 | 用户 / 商品 / 融资 / 合作方管理、平台概览、销售统计 | 管理后台（8 个标签页） |

实现要点：BCrypt 加盐哈希、JWT 白名单鉴权、`@RequireRole` + Service 层双重 RBAC、
统一 `Result` / `PageResult` 响应、全局异常处理、身份证脱敏存储；
课程项目规模小，分页 / 筛选 / 排序在 Service 层用 `selectAll()` + 内存处理（`BizUtil`），
避免大量动态 SQL。端到端验证（2026-11-28）：39 个读接口全部 `code:200`（0 个 501、
0 个服务端错误），POST / PUT / DELETE 写通路与角色隔离检查全部通过；
前端 `npm run build` 通过，23 个页面均产出构建产物。

### 6.2 交付边界与简化说明

- 已全部落地：20 实体 / 20 Mapper XML / 全部业务 Service / 23 个前端页面 / 全功能演示数据，
  后端 `NOT_IMPLEMENTED(501)` 仅保留为 `ResultCode` 枚举定义，不再被任何业务方法抛出。
- 课程项目简化：支付为模拟支付；商品封面图与融资申请资料支持**从本机选择文件上传**，
  保存在后端运行目录 `uploads/`，经 `/api/files/**` 读取，不依赖对象存储或外部 CDN；
  无短信 / 第三方登录；Redis 未启动不影响主流程。
- 生产部署请通过环境变量注入 `MYSQL_USER` / `MYSQL_PASSWORD` / `JWT_SECRET`，
  替换 `application-dev.yml` 中的本地默认口令。
- `docs/api-list.md` 记录《概要设计说明书》的 71 个设计接口；此外还有 10 个为页面补全的辅助接口
  （`/api/cart` GET/DELETE、`/api/purchase/{id}/responses`、`/api/purchase/{id}/responses/{responseId}/adopt`、
  `/api/question/{id}`、`/api/loan/pending`、`/api/risk/*`、`/api/stats/*` 等）。

## 七、文档对照

| 文档 | 落地位置 |
| --- | --- |
| 软件需求规格说明书 | 5 大模块 A~E、四类角色、接口路径 |
| 概要设计说明书 | 分层结构、15 Controller / 17 Service / 16 Mapper、71 个 REST 接口、23 个前端页面 |
| 详细设计报告 | 各模块输入输出、接口清单、页面路由 |
| 数据库设计说明书 | `sql/schema.sql`、20 实体、20 Mapper、状态枚举、29 索引 |
| 项目计划书 / 日程计划 / 可行性研究报告 | 技术栈版本、运行环境、模块划分与迭代顺序 |
