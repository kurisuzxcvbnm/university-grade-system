# Docker Compose 三容器实机验证记录

> 验证时间：2026-12-28
> 运行环境：GitHub Actions `ubuntu-latest`（Ubuntu 24.04，Docker Engine + Compose v2 预装）
> 工作流：`.github/workflows/docker-verify.yml`
> 触发方式：推送 `main` 分支（或手动 `workflow_dispatch`）
> 结果：**全部 11 个步骤成功**（`success`）

## 一、验证命令

工作流在检出源码后直接执行仓库根目录的 Compose 配置，不做任何额外修改：

```bash
docker compose up -d --build
```

## 二、三容器运行状态

```text
NAME           IMAGE                              COMMAND                  SERVICE    STATUS                    PORTS
ugs-backend    university-grade-system-backend    "sh -c 'java $JAVA_O…"   backend    Up 5 seconds              0.0.0.0:8080->8080/tcp, [::]:8080->8080/tcp
ugs-frontend   university-grade-system-frontend   "/docker-entrypoint.…"   frontend   Up 5 seconds              0.0.0.0:80->80/tcp, [::]:80->80/tcp
ugs-mysql      mysql:8.0                          "docker-entrypoint.s…"   mysql      Up 16 seconds (healthy)   0.0.0.0:3306->3306/tcp, [::]:3306->3306/tcp, 33060/tcp
```

- `ugs-mysql` 健康检查（`mysqladmin ping`）通过后，`ugs-backend` 才启动（`depends_on: condition: service_healthy`）。
- 后端启动约 10 秒后 `/api/health` 返回 `UP`。

## 三、数据库自动初始化核对

MySQL 容器首次启动自动执行 `sql/01_schema.sql` 与 `sql/02_test_data.sql`，核对结果：

```text
users   students  teachers  courses  teaching_classes  grades  appeals  avg_score
266     240       24        30       48                1343    12       81.57
```

中文状态与姓名按 utf8mb4 正确存储：

```text
username    status  status_hex    status_len  real_name   class_name
admin       正常    E6ADA3E5B8B8  2           教务管理员   NULL
T2026001    正常    E6ADA3E5B8B8  2           姜雨桐       NULL
2023010101  正常    E6ADA3E5B8B8  2           白泽宇      2023级计算机科学与技术1班
```

## 四、前端与 Nginx 反向代理

```text
GET / (frontend)                  -> 200
GET /login (SPA fallback)         -> 200
GET /api/health (via nginx)       -> 200  {"code":200,"message":"操作成功","data":{"status":"UP","version":"1.0.0","service":"university-grade-system"}}
<title>大学成绩管理系统 · 教务管理平台</title>
```

## 五、三角色登录与业务闭环（经 Nginx 代理 `http://localhost/api`）

```text
LOGIN OK: ADMIN 教务管理员 | TEACHER 姜雨桐 | 2023010101 2023级计算机科学与技术1班
OK   dashboard admin -> 操作成功
OK   dashboard teacher -> 操作成功
OK   dashboard student -> 操作成功
OK   meta -> 操作成功
OK   grades admin -> 操作成功
OK   grades teacher -> 操作成功
OK   grades student -> 操作成功
OK   statistics overview -> 操作成功
OK   statistics teacher -> 操作成功
OK   transcript student -> 操作成功
OK   transcript admin -> 操作成功
OK   appeals admin -> 操作成功
OK   appeals teacher -> 操作成功
OK   appeals student -> 操作成功
OK   enrollments -> 操作成功
OK   academic students -> 操作成功
OK   academic teaching-class -> 操作成功
OK   logs -> 操作成功
SAVE GRADE: 200 200 None
SUBMIT: 200 200 1
REVIEW: 200 200 1
STUDENT REVIEW BLOCKED: 200 403 仅教务管理员可复核成绩
APPEAL by owner: 200 200 操作成功
ALL_API_TESTS_PASSED
```

## 六、验证中发现并修复的问题

首次运行时全部容器均正常启动、数据也正确导入，但管理员登录返回 403「账号已被停用」。
在 CI 中加入 `HEX(status)` 诊断查询后确认：容器初始化 SQL 时客户端连接字符集按 latin1 解析，中文被双重编码（`正常` 变为 `æ­£å¸¸`，十六进制 `C3A6C2ADC2A3C3A5C2B8C2B8`）。

修复方式：在 `sql/01_schema.sql` 与 `sql/02_test_data.sql` 的 `USE university_grade_db;` 之后加入
`SET NAMES utf8mb4;`，重新执行后状态字节恢复为 `E6ADA3E5B8B8`，三方登录与全部接口检查通过。

## 七、本地复现

本机安装 Docker Desktop（Windows 需启用 WSL2 / Hyper-V）后，在项目根目录执行：

```bash
docker compose up -d --build
# 等待三个容器均为 healthy / Up
curl http://localhost/api/health
python3 scripts/api_e2e_check.py http://localhost/api
docker compose down -v
```
