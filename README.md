# 大学成绩管理系统（University Grade Management System）

基于 **Spring Boot 4 + Vue 3 + MyBatis + MySQL 8 + Docker** 的前后端分离高校成绩管理平台，适配教务管理员、任课教师、在校学生三类角色，覆盖院系/专业/班级/课程/开课/选课/成绩录入/审核复核/统计分析/成绩单打印全流程。

[![Docker Compose 三容器验证](https://github.com/kurisuzxcvbnm/university-grade-system/actions/workflows/docker-verify.yml/badge.svg)](https://github.com/kurisuzxcvbnm/university-grade-system/actions/workflows/docker-verify.yml)

> Docker Compose 三容器（MySQL + 后端 + 前端）已通过 GitHub Actions 实机启动验证，完整记录见 [docs/docker-verification.md](docs/docker-verification.md)。

## 一、技术栈

| 层次 | 技术 | 版本 |
|---|---|---|
| 后端 | Java / Spring Boot | JDK 21 / Spring Boot 4.2.1 |
| 持久层 | MyBatis Spring Boot Starter + MySQL Connector/J | 4.1.0 / 8.x |
| 认证 | JWT (jjwt) + BCrypt | 0.12.6 / Spring Security Crypto 7.2.1 |
| 前端 | Vue 3 + Vite + Pinia + Vue Router | 3.5 / 6.0 / 2.3 / 4.5 |
| UI / 图表 | Element Plus + ECharts | 2.9 / 5.6 |
| 部署 | Docker + Docker Compose + Nginx | MySQL 8.0 / Nginx 1.27 |

## 二、目录结构

```
university-grade-system/
├── docker-compose.yml          # 一键编排 MySQL + 后端 + 前端
├── sql/
│   ├── 01_schema.sql           # 13 张业务表建表脚本
│   └── 02_test_data.sql        # 全量业务测试数据（统一密码 123456）
├── scripts/
│   └── api_e2e_check.py        # 端到端接口检查脚本（本地 / Docker 均可运行）
├── docs/
│   ├── docker-verification.md  # 三容器实机验证记录
│   ├── AI_USAGE.md             # AI 使用说明
│   └── AI_CONVERSATION.md      # 与 AI 的对话记录
├── .github/workflows/
│   └── docker-verify.yml       # CI：docker compose up -d --build 三容器验证
├── backend/                    # Spring Boot 4 后端
│   ├── Dockerfile
│   └── src/main/java/com/example/gradesystem/
│       ├── common/             # 统一响应、异常、全局处理
│       ├── config/             # JWT、拦截器、CORS、认证上下文
│       ├── entity/             # 13 个实体类
│       ├── mapper/             # 13 个 Mapper 接口（注解式 SQL）
│       ├── service/            # 认证、成绩、统计、教务、复核业务
│       ├── controller/         # REST API 控制器
│       └── dto/                # 请求 DTO
└── frontend/                   # Vue 3 前端
    ├── Dockerfile / nginx.conf
    └── src/
        ├── api / router / store / styles / layout / utils
        └── views/              # 登录、工作台、成绩管理、统计分析、成绩单、选课、复核、基础数据、日志、个人中心
```

## 三、Docker 一键部署（推荐演示方式）

```bash
cd university-grade-system
docker compose up -d --build
```

- 前端访问：<http://localhost/>
- 后端接口：<http://localhost:8080/api/health>
- MySQL：`localhost:3306`，数据库 `university_grade_db`，账号 `root` / `root123456`

首次启动 MySQL 容器会自动执行 `sql/01_schema.sql` 与 `sql/02_test_data.sql` 完成建库与数据初始化。若需重置数据：`docker compose down -v && docker compose up -d --build`。

推送 `main` 分支会触发 `.github/workflows/docker-verify.yml`，在 Ubuntu 运行器上真实执行 `docker compose up -d --build`，校验三容器状态、数据库初始化数据量、前端页面与 Nginx 反代、三角色登录及业务闭环，验证记录见 [docs/docker-verification.md](docs/docker-verification.md)。

## 四、本地开发运行

```bash
# 1. 初始化数据库（MySQL 8.0）
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_test_data.sql

# 2. 启动后端（JDK 21 + Maven 3.9+）
cd backend && mvn spring-boot:run

# 3. 启动前端（Node 22+）
cd frontend && npm install && npm run dev
# 访问 http://localhost:5173
```

## 五、演示账号（密码统一为 `123456`）

| 角色 | 账号 | 说明 |
|---|---|---|
| 教务管理员 | `admin` / `admin2` | 基础数据维护、成绩复核、导出、统计、日志 |
| 任课教师 | `T2026001` ~ `T2026024` | 教学班成绩录入/提交、班级成绩分析 |
| 在校学生 | `2023010101` 等学号 | 成绩查询、GPA 与班级排名、成绩单打印、复核申请 |

登录页提供三类角色的「一键填充」按钮，便于演示。

## 六、测试数据规模

- 4 个院系、8 个专业、16 个行政班级、24 名教师、240 名学生
- 30 门课程、3 个学期、48 个开课教学班
- 266 个系统账号、1343 条选课记录、1343 条成绩记录、12 条复核申请、20 条操作日志

## 七、成绩计算规则

- 有实验成绩：`总评 = 平时 × 30% + 期中 × 20% + 期末 × 40% + 实验 × 10%`
- 无实验成绩：`总评 = 平时 × 30% + 期中 × 20% + 期末 × 50%`
- 绩点换算：≥90→4.0，≥85→3.7，≥80→3.0，≥75→2.7，≥70→2.0，≥65→1.7，≥60→1.0，其余 0
- 学分绩点 = 课程绩点 × 学分；GPA = 总学分绩点 / 总学分
- 成绩流转：`草稿`（教师录入）→ `已提交`（提交教务）→ `已复核`（管理员归档，教师不可直接修改）

## 八、核心 API 一览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 登录签发 JWT |
| GET | `/api/auth/me` | 当前用户信息（含关联档案） |
| GET | `/api/dashboard` | 角色化工作台汇总 |
| GET | `/api/meta` | 院系/专业/班级/师生/课程/学期字典 |
| GET/POST/PUT/DELETE | `/api/academic/{resource}` | 基础数据 CRUD（管理员） |
| GET | `/api/grades` | 多条件成绩分页查询（按角色隔离） |
| POST | `/api/grades` | 录入/修改成绩（自动核算总评与绩点） |
| POST | `/api/grades/submit` | 批量提交审核 |
| POST | `/api/grades/review` | 管理员复核通过/驳回 |
| GET | `/api/grades/export` | 成绩 CSV 导出（带 BOM） |
| GET | `/api/statistics/overview` | 全校成绩分布、班级/课程统计 |
| GET | `/api/statistics/teacher/{id}` | 教学班成绩分析 |
| GET | `/api/statistics/transcript` | 学生成绩单与班级排名 |
| GET/POST/PUT | `/api/appeals` | 成绩复核申请与处理 |
| GET/POST/DELETE | `/api/enrollments` | 选课名单查询与维护 |
| GET | `/api/logs` | 操作日志 |

## 九、界面特性

- 深蓝侧边栏 + 浅色卡片式现代教务风格，侧栏可折叠，移动端自适应
- 三类角色菜单与数据权限隔离，登录页支持演示账号一键填充
- ECharts 可视化：分数段分布、学期均分趋势、班级对比、课程不及格率、审核状态饼图
- 成绩录入实时预估总评，成绩单支持浏览器打印

## 十、AI 使用说明与对话记录

- [docs/AI_USAGE.md](docs/AI_USAGE.md)：使用的 AI 工具与模型（WorkBuddy / DeepSeek-V4.1-Flash）、参与完成的功能及验证方式
- [docs/AI_CONVERSATION.md](docs/AI_CONVERSATION.md)：本次课程设计中与 AI 的完整对话记录（Markdown 格式）
