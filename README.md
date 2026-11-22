# 融销通 · 基于数字经济的农产品融销一体平台（项目框架）

> 课程项目框架代码，依据 7 份项目文档（可行性研究报告、项目计划书、项目日程计划、
> 软件需求规格说明书、概要设计说明书、详细设计报告、数据库设计说明书）1:1 落地生成。
> 当前交付为**可导入 IntelliJ IDEA、可编译、可启动的项目骨架**，业务方法留有 `TODO` 标记。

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
│       │   ├── common/               # Result / ResultCode / PageResult / 异常与全局处理
│       │   ├── config/               # WebMvc(CORS+拦截器) / Redis / Jackson
│       │   ├── security/             # JwtUtil / JwtInterceptor / UserContext / @RequireRole
│       │   ├── enums/                # 角色与 16 类状态枚举（取值来自数据库设计说明书）
│       │   ├── entity/               # 20 张表对应的 20 个实体类
│       │   ├── dto/                  # 核心请求 DTO 与分页查询对象
│       │   ├── mapper/               # 16 个 Mapper 接口
│       │   ├── service/ + impl/      # 17 个服务接口与实现
│       │   └── controller/           # 15 个业务控制器 + 1 个自检控制器，71 个 REST 接口
│       └── resources/
│           ├── application*.yml      # 数据源 / Redis / MyBatis / JWT 配置
│           └── mapper/               # 16 个 Mapper XML（ResultMap + 基础 CRUD）
├── frontend/                         # Vue3 + Vite 前端骨架（23 个页面占位）
├── sql/
│   ├── schema.sql                    # 20 张表 + 29 个索引（按数据库设计说明书生成）
│   └── init-data.sql                 # 演示用公告 / 专家 / 知识文章
├── docs/
│   └── api-list.md                   # 71 个接口清单（按控制器分组）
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
SOURCE sql/init-data.sql;    -- 可选演示数据
```

修改 `backend/src/main/resources/application-dev.yml` 中的数据库账号密码；
Redis 默认 `localhost:6379`，未启动时不影响启动，仅缓存相关功能不可用。

## 五、启动与验证

### 5.1 本机快速运行（Windows 实测步骤）

启动顺序：**先建库 → 起后端（8080）→ 起前端（5173）**。

```bash
# ① 建库与初始化（只需做一次；mysql 命令不在 PATH 时写客户端完整路径）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS rongxiaotong DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p rongxiaotong < sql/schema.sql
mysql -uroot -p rongxiaotong < sql/init-data.sql    # 可选演示数据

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
| `GET http://localhost:8080/api/meta` | `code:200`，返回模块数 / 20 张表 / 71 个接口等元信息 |
| `GET http://localhost:8080/api/health` | `code:200`，`data.status = UP` |
| `http://localhost:5173` | 登录后可见商城首页（公告 / 商品卡片 / 搜索分页）、商品详情、发布商品、知识中心等真实页面 |
| `http://localhost:5173/api/meta` | 与直连 8080 结果一致（代理生效） |
| 未登录访问 `/api/user/profile` | 响应体 `code:401 请先登录`（HTTP 状态仍为 200，统一 Result 包装） |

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
- **部分页面点不动、接口返回 501**：融资、订单、采购、问答等模块仍是 TODO 骨架，详见第六节；
  商城与登录闭环已可完整使用。
- **注册报 `Unknown column 'user_id'`**：若库中已存在旧版 `sys_user`（`id` / `role varchar` / `create_time`），
  `CREATE TABLE IF NOT EXISTS` 会跳过它。先执行 `RENAME TABLE sys_user TO sys_user_legacy`（旧数据不丢），
  再执行 `sql/schema.sql` 中该表的建表语句即可。本机已完成该迁移，旧表 5 行数据保存在 `sys_user_legacy`。

### 5.2 演示账号（本机数据库）

| 账号 | 密码 | 角色 | 能做什么 |
| --- | --- | --- | --- |
| `farmer01` | `123456` | 农户 | 浏览商城、发布 / 编辑 / 上下架商品、实名认证、修改密码 |
| `investor01` | `123456` | 投资方 | 浏览商城与文章（发布商品会返回 403） |

也可在注册页新建账号；公告与知识文章来自 `sql/init-data.sql`，商品为登录后通过发布接口录入的演示数据。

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
```

- `GET /api/meta` → 返回框架版本、模块、表数量、接口数量等元信息；
- `GET /api/health` → 健康检查；
- `POST /api/auth/register`、`POST /api/auth/login` 为白名单接口；其余接口需在请求头带
  `Authorization: Bearer <JWT>`；
- 统一响应：`{ "code": 200, "message": "操作成功", "data": ..., "timestamp": ... }`。

## 六、已实现功能与交付边界

### 6.1 已落地的前后端功能（商城 + 登录闭环）

| 模块 | 后端接口 | 前端页面 |
| --- | --- | --- |
| 用户与权限 | `POST /api/auth/register`、`/login`、`/logout`、`/refresh`；`GET/PUT /api/user/profile`；`POST /api/user/verify`；`PUT /api/user/password` | 登录、注册、个人中心（资料 / 实名认证 / 改密） |
| 销售服务 | `POST/PUT /api/goods`、`PUT /api/goods/{id}/status`、`GET /api/goods`（分页 / 品类 / 排序）、`/search`、`/{id}` | 商城首页（公告 + 搜索 + 分页）、商品详情、商品发布 / 编辑 / 上下架 |
| 系统管理 | `GET /api/notice` 分页；`POST/PUT/DELETE /api/notice`（仅管理员） | 商城首页公告条 |
| 农技服务 | `GET /api/knowledge`（分页 / 分类 / 关键词）、`/categories`、`/{id}`（阅读量自增）；`POST /api/knowledge` | 知识中心列表、文章详情 |

实现要点：BCrypt 加盐哈希、JWT 白名单鉴权、`@RequireRole` 限制写操作仅农户、
Mapper 动态分页与白名单排序（无 SQL 注入）、身份证脱敏存储、统一 `Result` / `PageResult` 响应。
端到端 29 项接口检查全部通过（注册 → 登录 → 发布 → 浏览 / 搜索 / 详情 → 文章 → 权限校验）。

### 6.2 骨架已完成的部分

| 已完成 | 说明 |
| --- | --- |
| 项目骨架与构建配置 | Maven、多环境配置、启动类、IDEA 可直接导入 |
| 数据层 | 20 实体 / 20 建表语句 / 29 索引 / 16 Mapper 接口 + XML（基础 CRUD 可用） |
| 接口层 | 15 个业务 Controller（+1 自检）、71 个 REST 接口路径与 HTTP 方法、17 Service 接口 + 实现 |
| 基础设施 | 统一响应、全局异常、JWT 拦截、RBAC 注解、Redis 模板、CORS、状态枚举 |
| 前端骨架 | 路由、Axios 封装、Pinia 用户状态、23 个页面占位 |
| 文档 | `docs/api-list.md` 接口清单、本 README |

其余业务（融资、订单、采购、问答、专家、预约、审核、放款、统计、管理后台）仍为**骨架占位**：
Service 方法抛出 `NOT_IMPLEMENTED(501)`，由全局异常处理器转成统一响应，并保留 `TODO` 与需求编号；
对应前端页面仍显示「页面骨架已生成」提示。后续按模块逐一把 `TODO` 替换为业务逻辑即可。

## 七、文档对照

| 文档 | 落地位置 |
| --- | --- |
| 软件需求规格说明书 | 5 大模块 A~E、四类角色、接口路径 |
| 概要设计说明书 | 分层结构、15 Controller / 17 Service / 16 Mapper、71 个 REST 接口、23 个前端页面 |
| 详细设计报告 | 各模块输入输出、接口清单、页面路由 |
| 数据库设计说明书 | `sql/schema.sql`、20 实体、16 Mapper、状态枚举、29 索引 |
| 项目计划书 / 日程计划 / 可行性研究报告 | 技术栈版本、运行环境、模块划分与迭代顺序 |
