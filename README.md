# 在线考试系统（OnlineExam）

融合大模型评测的在线考试系统，面向高校教学场景，提供题库管理、智能组卷、在线考试、自动/AI/手动判卷及多重防作弊能力。

## 功能概览

### 管理员端（SUPER_ADMIN）

- 系统仪表盘与数据统计
- 用户管理（CRUD、Excel 批量导入、角色分配、密码重置）
- 角色与权限管理、菜单管理
- 专业 / 班级管理
- IP 访问规则（白名单 / 黑名单）
- 使用说明文档

### 教师端（TEACHER）

- 课程与班级课程关联管理
- 题库管理（六种题型、知识点、标签、图片、Excel 批量导入）
- 智能组卷与手动组卷
- 考试创建、发布、监控与定时自动结束
- 成绩分析与手动判卷
- 学生管理

### 学生端（USER）

- 按课程筛选考试列表（进行中 / 即将开始 / 已完成）
- 考前人脸认证（Coze 工作流）
- 在线答题（题目/选项乱序、自动保存、全屏切屏监控）
- 程序题在线编码与 Docker 沙箱运行
- 成绩查看与考后回顾

### 安全与智能能力

| 能力 | 说明 |
|------|------|
| JWT + Redis 会话 | 登录态双校验，支持「记住我」（30 天）与普通模式（24 小时） |
| IP 访问控制 | 管理员配置白/黑名单；考试会话绑定开考 IP，防止异地续考 |
| 考前人脸认证 | 摄像头截图上传 R2，调用 Coze work1 工作流核验身份 |
| AI 自动判题 | 填空题 / 主观题调用 Coze work2 工作流评分，结果回写系统 |
| 程序题沙箱 | Docker 隔离执行 Java / Python / C / C++，限制 CPU、内存与超时 |
| 防作弊 | 全屏监控、切屏检测、服务器时间同步、题目与选项乱序 |

### 支持题型

单选题、多选题、判断题、填空题、主观题、程序题

## 技术栈

### 后端

| 类别 | 技术 |
|------|------|
| 框架 | Spring Boot 3.5.5、Spring Security、Spring Data JPA |
| 语言 | Java 17 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis（验证码、JWT 会话） |
| 认证 | JWT（jjwt 0.12.3） |
| 文档 | SpringDoc OpenAPI（Swagger UI） |
| 文件 | EasyExcel / Apache POI（Excel 导入）、AWS S3 SDK（Cloudflare R2） |
| 沙箱 | docker-java 3.3.6 |
| 构建 | Maven |

### 前端

| 类别 | 技术 |
|------|------|
| 框架 | Vue 3.5、Vue Router 4 |
| UI | Element Plus |
| HTTP | Axios |
| 编辑器 | CodeMirror 6（程序题） |
| 构建 | Vite 7 |

### 外部服务（可选）

- **Coze 智能体**：AI 判题、考前人脸认证（需本地代理，默认 `http://localhost:8888`）
- **Cloudflare R2**：题目图片、人脸截图对象存储
- **Docker Desktop**：程序题代码执行（Windows 默认 `tcp://localhost:2375`）
- **Cloudflare Tunnel**：`start-all.bat` 一键启动时用于 Coze 公网回调

## 项目结构

```
OnlineExam/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/example/onlineexam/
│   │   ├── config/             # Security、JWT、Redis、CORS、Swagger、Coze、R2
│   │   ├── controller/         # REST API（23 个控制器）
│   │   ├── service/            # 业务逻辑
│   │   ├── repository/         # JPA 数据访问
│   │   ├── entity/             # 实体类（24 个）
│   │   ├── dto/                # 请求/响应对象
│   │   ├── util/               # JWT、密码、IP、R2 等工具
│   │   ├── exception/          # 全局异常处理
│   │   └── aspect/             # 请求日志切面
│   ├── src/main/resources/
│   │   └── application.yml     # 主配置文件
│   ├── exam_system.sql         # 数据库建表脚本
│   ├── API接口文档.md           # 详细 API 文档
│   └── R2存储配置说明.md        # R2 配置指南
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/                # API 封装（user.js、admin.js）
│   │   ├── router/             # 路由与权限守卫
│   │   ├── views/
│   │   │   ├── admin/          # 管理员页面
│   │   │   ├── teacher/        # 教师页面
│   │   │   ├── student/        # 学生考试页面
│   │   │   └── user/           # 个人资料
│   │   └── utils/              # Axios 封装、全屏监控、服务器时间
│   └── vite.config.js          # 开发代理（/api → :8080）
├── redis/                      # Windows 便携版 Redis
├── start-all.bat               # 一键启动 Redis + 前端 + 后端 + Tunnel
└── README.md
```

## 环境要求

| 依赖 | 版本 | 必需 |
|------|------|------|
| JDK | 17+ | 是 |
| Maven | 3.6+ | 是 |
| Node.js | 16+ | 是 |
| MySQL | 8.0+ | 是 |
| Redis | 6.0+ | 是（验证码与会话） |
| Docker Desktop | 最新 | 否（程序题需要） |
| Coze 本地代理 | — | 否（AI 判题 / 人脸认证需要） |

## 快速开始

### 1. 初始化数据库

```sql
CREATE DATABASE exam_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入表结构：

```bash
mysql -u root -p exam_system < backend/exam_system.sql
```

### 2. 修改配置

编辑 `backend/src/main/resources/application.yml`，至少配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/exam_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: <你的密码>
```

JWT 过期时间（单位：秒）：

```yaml
jwt:
  expiration: 86400          # 普通登录 24 小时
  rememberExpiration: 2592000  # 记住我 30 天
```

### 3. 启动 Redis

```bash
# Windows（项目自带）
redis/redis-server.exe

# 或系统已安装的 Redis
redis-server
```

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：http://localhost:8080

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：http://localhost:3000

开发环境下，Vite 将 `/api` 代理到 `http://localhost:8080`。如需模拟客户端 IP（IP 白名单调试），可在 `frontend/.env.development.local` 中设置：

```
VITE_DEV_MOCK_CLIENT_IP=10.20.30.40
```

### 6. 一键启动（Windows）

```bash
start-all.bat
```

依次启动 Redis、前端、后端及 Cloudflare 临时隧道（供 Coze 人脸认证回调使用）。

## 可选服务配置

### Cloudflare R2（题目图片 / 人脸截图）

参考 `backend/R2存储配置说明.md`。敏感密钥通过环境变量注入：

```bash
# Windows
set R2_ACCESS_KEY=your-access-key
set R2_SECRET_KEY=your-secret-key

# Linux / macOS
export R2_ACCESS_KEY=your-access-key
export R2_SECRET_KEY=your-secret-key
```

### Coze 智能体（AI 判题 / 人脸认证）

在 `application.yml` 中配置 `coze.*`，Token 建议通过环境变量设置：

```bash
set COZE_API_TOKEN=your-coze-token
```

### Docker（程序题执行）

确保 Docker Desktop 已运行。Windows 需在 Docker 设置中开启 TCP 2375，或修改：

```yaml
docker:
  execution:
    host: tcp://localhost:2375
    timeout: 5
    memory: 256m
    cpus: 0.5
```

## 角色与路由

| 角色 | 路由前缀 | 说明 |
|------|----------|------|
| SUPER_ADMIN | `/admin` | 系统管理 |
| TEACHER | `/teacher` | 教学与考试管理 |
| USER | `/user` | 学生考试 |

登录支持图形验证码；勾选「记住我」后 Token 有效期 30 天且最多保留 3 个并发会话，未勾选则为 24 小时单会话。

## API 文档

- **Swagger UI**：http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**：http://localhost:8080/api-docs
- **详细文档**：[`backend/API接口文档.md`](backend/API接口文档.md)

### 主要接口模块

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 认证 | `/api/auth` | 登录、注册、验证码、登出 |
| 用户 | `/api/user` | 个人资料、密码修改 |
| 管理 | `/api/admin` | 用户、角色、权限、仪表盘、IP 规则 |
| 题库 | `/api/questions` | 题目 CRUD、Excel 导入 |
| 试卷 | `/api/papers` | 智能组卷、手动组卷 |
| 考试 | `/api/exams` | 考试 CRUD、判卷、成绩分析 |
| 学生考试 | `/api/student/exams`、`/api/student/exam` | 考试列表、答题、提交 |
| 人脸认证 | `/api/student/face-verify` | Coze work1 工作流 |
| AI 判题 | `/api/ai` | Coze work2 工作流及结果回调 |
| 代码执行 | `/api/code` | Docker 沙箱运行 |
| 文件存储 | `/api/storage` | R2 图片上传 |
| 教学组织 | `/api/majors`、`/api/classes`、`/api/courses` | 专业、班级、课程 |

## 开发说明

### 后端分层

```
Controller → Service → Repository → Entity
```

统一响应格式 `ApiResponse<T>`（`code=200` 为成功），业务异常由 `GlobalExceptionHandler` 统一处理。

### 前端约定

- API 请求统一走 `src/utils/request.js`（自动附加 `Authorization: Bearer <token>`）
- 路由守卫按角色（`SUPER_ADMIN` / `TEACHER` / `USER`）拦截未授权访问
- 考试页面使用 `fullscreenMonitor.js` 进行全屏与切屏检测

### 提交规范

```
feat:     新功能
fix:      修复缺陷
docs:     文档更新
style:    代码格式
refactor: 重构
test:     测试
chore:    构建/工具变动
```

## 许可证

MIT License
