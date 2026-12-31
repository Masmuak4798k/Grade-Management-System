# 大学成绩管理系统（University Grade Management System）

江西理工大学工业软件学院《Java Web 应用》课程设计项目。
技术栈：**Spring Boot 4.1.4 + Vue 3 + MyBatis + MySQL 8 + JWT + Docker**。

系统面向高校教务场景，覆盖“教务管理员 — 教师 — 学生”三类角色，实现基础数据管理、教学班编排、网上选课、成绩录入与审核、成绩统计与不及格预警等核心业务。

---

## 一、目录结构

```
grade-system/
├── backend/                     # 后端工程（Spring Boot 4 + MyBatis）
│   ├── src/main/java/com/jxust/grade/
│   │   ├── common/              # 统一响应、分页、异常
│   │   ├── config/              # Web 配置、密码编码器、全局异常处理
│   │   ├── security/            # JWT、鉴权拦截器、角色注解
│   │   ├── entity/ mapper/ dto/ # 实体、Mapper 接口、传输对象
│   │   ├── service/             # 业务层
│   │   └── controller/          # 表现层（REST 接口）
│   ├── src/main/resources/
│   │   ├── application.yml      # 数据源、MyBatis、JWT 配置
│   │   └── mapper/*.xml         # MyBatis SQL 映射
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    # 前端工程（Vue 3 + Vite + Element Plus）
│   ├── src/api/ store/ router/  # 接口封装、状态管理、路由
│   ├── src/layout/ views/       # 布局与页面
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── sql/                         # 建表脚本 + 测试数据脚本
│   ├── 01_grade_system_schema.sql
│   └── 02_grade_system_data.sql
├── docs/                        # 设计报告与运行截图
└── docker-compose.yml           # 一键部署（MySQL + 后端 + 前端）
```

## 二、功能概览

| 角色 | 功能 |
| --- | --- |
| 教务管理员 | 学生/教师/专业/班级/课程/学期管理，教学班编排，成绩审核（通过/驳回/审核记录），成绩统计（课程平均分、成绩分布、班级排名、不及格预警） |
| 教师 | 查看本人教学班，录入平时与期末成绩（自动计算总评与绩点），保存草稿/提交审核 |
| 学生 | 网上选课与退课，查询各学期成绩与绩点，查看学分完成情况，修改密码 |

## 三、本地运行

### 1. 准备数据库

```bash
mysql -uroot -p < sql/01_grade_system_schema.sql
mysql -uroot -p < sql/02_grade_system_data.sql
```

### 2. 启动后端（默认 8080 端口）

```bash
cd backend
mvn clean package -DskipTests
java -jar target/grade-system.jar
# 如需修改数据库连接，可用环境变量覆盖：
# DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD/JWT_SECRET
```

### 3. 启动前端（默认 5173 端口）

```bash
cd frontend
npm install
npm run dev          # 开发模式，/api 代理到 http://127.0.0.1:8080
# 如后端端口不同：VITE_PROXY_TARGET=http://127.0.0.1:18085 npm run dev
npm run build        # 生产构建，产物在 dist/
```

### 4. 演示账号（统一密码 123456）

| 角色 | 账号 | 姓名 |
| --- | --- | --- |
| 教务管理员 | admin | 系统管理员 |
| 教师 | T1001 | 刘廷苍 |
| 学生 | 2023010101 | 赵浩然 |

## 四、Docker 部署（推荐演示方式）

```bash
docker compose up -d --build     # 首次启动会自动建表并导入测试数据
docker compose ps                # 查看容器状态
docker compose logs -f backend   # 查看后端日志
```

启动完成后访问 **http://localhost:8000**，Nginx 会把 `/api` 请求反向代理到后端容器。
停止与清理：

```bash
docker compose down              # 停止容器
docker compose down -v           # 停止并删除数据卷（下次启动会重新导入测试数据）
```

容器说明：

| 服务 | 镜像 | 端口 | 说明 |
| --- | --- | --- | --- |
| mysql | mysql:8.0 | 13306→3306 | 挂载 `sql/` 到 `/docker-entrypoint-initdb.d`，首次启动自动初始化；宿主机用 13306 避免与本地 MySQL 冲突 |
| backend | 本地构建 | 8080 | 多阶段构建，JDK 21 运行，`/api/health` 健康检查 |
| frontend | 本地构建 | 8000→80 | Nginx 托管静态资源并反代 `/api`，等 backend 健康后再启动 |

### Docker 演示前自检清单

本仓库的容器编排已完成编写与结构校验，但未在真实容器环境中构建过。首次演示前请按下面顺序走一遍，避免现场卡住：

1. `docker --version` 与 `docker compose version` 可用；确认本机 8000、8080、13306 三个端口未被占用（mysql 已默认映射到宿主机 13306，容器之间仍走 3306 内网通信，不受本机 MySQL 影响）。
2. `docker compose up -d --build` 首次构建约 5~10 分钟（拉基础镜像 + Maven 打包 + npm 构建）；网络较慢时可先配置镜像加速。
3. `docker compose ps` 等 mysql 与 backend 变为 `healthy` 再访问页面（backend 等 mysql 健康后启动，frontend 等 backend 健康后启动，不必手工等待）。
4. 访问 `http://localhost:8000`，用 `admin / 123456` 登录；若页面能打开但接口报 502，说明后端还未就绪，稍等或 `docker compose logs -f backend` 看启动日志。
5. 数据要重置时用 `docker compose down -v` 再启动，初始化脚本会按 `01_`、`02_` 的文件名顺序重新执行。

## 五、上传 GitHub

```bash
git init
git add .
git commit -m "feat: 大学成绩管理系统课程设计（Spring Boot 4 + Vue 3）"
git branch -M main
git remote add origin https://github.com/<你的用户名>/grade-system.git
git push -u origin main
```

`.gitignore` 已排除 `backend/target/`、`frontend/node_modules/`、`frontend/dist/`，仓库体积保持在几 MB 以内。上传后把仓库地址填进设计报告 6.2 节（或课程提交说明）即可。

## 六、接口约定

- 统一响应：`{"code":200,"message":"操作成功","data":{...}}`，`401` 未登录、`403` 无权限、`500` 业务异常。
- 认证方式：登录后返回 JWT，后续请求携带请求头 `Authorization: Bearer <token>`。
- 分页参数：`pageNum`（默认 1）、`pageSize`（默认 10），返回 `{records,total,pageNum,pageSize}`。
- 健康检查：`GET /api/health`。

## 七、成绩计算规则

- 总评成绩 = 平时成绩 × 平时占比 + 期末成绩 ×（1 - 平时占比），保留两位小数。
- 绩点：总评 ≥ 60 时 `(总评 - 50) / 10`，最高 5.0；总评 < 60 时绩点为 0。
- 成绩状态：`0 草稿 → 1 待审核 → 2 已通过（发布）`，教务可驳回为 `3 已驳回`，驳回后教师可修改重新提交。
- 学生端只展示审核通过（状态 2）的成绩，未发布课程显示“待发布”。

## 八、说明

本项目为课程设计作品，用于教学演示；生产环境部署前请修改 `JWT_SECRET`、数据库口令，并开启 HTTPS。
