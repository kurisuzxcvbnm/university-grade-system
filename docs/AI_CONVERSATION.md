# 与 AI 的对话记录

> **AI 工具**：WorkBuddy 桌面端 AI 助手
> **使用模型**：DeepSeek-V4.1-Flash
> **对话时间**：2026 年 12 月 28 日
> **说明**：以下为本次「大学成绩管理系统」课程设计过程中与 AI 的对话，按开发流程整理。

---

## 第 1 轮：选题与技术方案

**我**：

老师布置了 Java Web 课程设计，我选「大学成绩管理系统」。要求用 Spring Boot 4 + Vue 3，要适配高校真实教务场景（多角色、多专业、多班级、多课程），测试数据要全，还要上传 GitHub 并用 Docker 部署演示，报告按模板写。帮我定个整体方案。

**AI**：

好的。先确认报告模板的结构：封面、目录、引言、需求分析、系统设计、系统实现、系统测试、部署与运行说明、总结与展望、附录，共 10 个部分。

结合题目要求，建议技术方案如下：

| 层次 | 选型 | 版本 |
|---|---|---|
| 后端框架 | Spring Boot | 4.2.1 |
| 持久层 | MyBatis Spring Boot Starter + MySQL Connector/J | 4.1.0 / 8.x |
| 认证 | JWT（jjwt）+ BCrypt | 0.12.6 / Spring Security Crypto 7.2.1 |
| 数据库 | MySQL | 8.0 |
| 前端 | Vue 3 + Vite + Pinia + Vue Router | 3.5 / 6.0 |
| UI 与图表 | Element Plus + ECharts | 2.9 / 5.6 |
| 部署 | Docker Compose + Nginx | MySQL 8.0 / Nginx 1.27 |

业务上覆盖三类角色：教务管理员、任课教师、在校学生。建议的开发顺序是：需求与数据库设计 → 测试数据 → 后端接口 → 前端页面 → 联调测试 → Docker 部署 → 设计报告。

**我**：

可以，就按这个来。先从数据库设计开始吧。

---

## 第 2 轮：角色权限与成绩规则

**我**：

三种角色分别能做什么？成绩怎么计算？我需要在报告里写清楚。

**AI**：

菜单与数据权限可以这样划分：

| 角色 | 功能范围 | 数据范围 |
|---|---|---|
| 教务管理员 | 基础数据维护、成绩复核、统计报表、复核申请处理、日志查询 | 全校数据 |
| 任课教师 | 教学班成绩录入、修改、提交审核、教学班成绩分析 | 仅本人任教的教学班 |
| 在校学生 | 成绩查询、GPA 与班级排名、成绩单打印、复核申请 | 仅本人数据 |

成绩核算规则：

- 有实验成绩：`总评 = 平时 × 30% + 期中 × 20% + 期末 × 40% + 实验 × 10%`
- 无实验成绩：`总评 = 平时 × 30% + 期中 × 20% + 期末 × 50%`，总评四舍五入保留 1 位小数
- 绩点换算：≥90 → 4.0，≥85 → 3.7，≥80 → 3.0，≥75 → 2.7，≥70 → 2.0，≥65 → 1.7，≥60 → 1.0，其余 0
- 学分绩点 = 绩点 × 学分；GPA = 总学分绩点 ÷ 总学分；≥60 为通过

**我**：

成绩状态为什么要分三步？

**AI**：

为了让成绩有审核留痕，防止教师随意改动：

`草稿`（教师录入、可修改）→ `已提交`（教师提交，不能再直接改）→ `已复核`（管理员复核归档，教师不可修改，如需更正走复核申请流程）。

同时每次关键操作写入操作日志，满足教务场景的可追溯要求。

---

## 第 3 轮：数据库表设计

**我**：

帮我设计数据库表，尽量符合第三范式，把表结构发我看看。

**AI**：

共设计 13 张表：

| 表名 | 说明 | 关键字段 |
|---|---|---|
| `sys_user` | 统一账号表 | username、password(BCrypt)、role、real_name、status |
| `department` | 院系 | name、code |
| `major` | 专业 | department_id、name、code |
| `class_info` | 行政班级 | major_id、grade、name |
| `teacher` | 教师档案 | user_id、teacher_no、department_id、title |
| `student` | 学生档案 | user_id、student_no、class_id、enrollment_year |
| `course` | 课程 | code、name、credit、hours、course_type、has_lab |
| `semester` | 学期 | name、start_date、end_date、is_current |
| `teaching_class` | 教学班（开课） | course_id、teacher_id、semester_id、class_name、capacity |
| `enrollment` | 选课记录 | teaching_class_id、student_id、enroll_time |
| `grade` | 成绩 | teaching_class_id、student_id、平时/期中/期末/实验、总评、绩点、等级、状态、审核人 |
| `grade_appeal` | 成绩复核申请 | grade_id、student_id、reason、status、handler_id、reply |
| `audit_log` | 操作日志 | user_id、username、role、action、detail、created_at |

核心表建表示例：

```sql
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT '管理员/教师/学生',
  real_name VARCHAR(50) NOT NULL,
  status VARCHAR(20) DEFAULT '正常',
  created_at VARCHAR(30),
  last_login_at VARCHAR(30)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统账号表';

CREATE TABLE grade (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  teaching_class_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  regular_score DECIMAL(5,1) NOT NULL DEFAULT 0,
  midterm_score DECIMAL(5,1) DEFAULT 0,
  final_score DECIMAL(5,1) NOT NULL,
  lab_score DECIMAL(5,1) DEFAULT NULL,
  total_score DECIMAL(5,1) NOT NULL,
  grade_point DECIMAL(3,1) NOT NULL,
  credit_point DECIMAL(5,2) NOT NULL,
  letter_grade VARCHAR(20) NOT NULL,
  pass_status VARCHAR(20) NOT NULL,
  status VARCHAR(20) DEFAULT '草稿',
  UNIQUE KEY uk_grade (teaching_class_id, student_id),
  CONSTRAINT fk_gr_student FOREIGN KEY (student_id) REFERENCES student(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';
```

几个设计点：账号与档案分表，`sys_user` 只管登录，`student`/`teacher` 存业务档案；教学班作为开课实体连接课程、教师、学期；`grade` 对 `(teaching_class_id, student_id)` 建唯一索引，防止重复录入；成绩冗余存储总评、绩点、等级，便于查询统计。

**我**：

测试数据要准备多少才够演示？

**AI**：

建议覆盖完整的教务规模：

- 4 个院系、8 个专业、16 个行政班级、24 名教师、240 名学生
- 30 门课程、3 个学期、48 个教学班
- 266 个系统账号、1343 条选课记录、1343 条成绩、12 条复核申请、20 条操作日志

所有账号统一密码 `123456`（数据库里存 BCrypt 哈希），其中管理员 `admin`、教师 `T2026001`、学生 `2023010101` 作为演示账号。成绩用固定随机种子生成，保证可复现，整体平均分约 81.6。

**我**：

导入 SQL 时报 `ERROR 1064`，你帮我看下。

**AI**：

原因是生成脚本里部分专业名、课程名中的字符串没有正确加单引号。修复转义后重新导入成功，核对结果：`users=266, students=240, grades=1343, appeals=12, avg_score=81.57`。

---

## 第 4 轮：后端实现

**我**：

后端代码按什么结构写？给几个关键实现。

**AI**：

按标准分层：

```
com.example.gradesystem
├── common      Result<T>、BusinessException、GlobalExceptionHandler
├── config      JwtUtil、AuthContext、AuthInterceptor、WebConfig
├── entity      13 个实体类
├── mapper      13 个注解式 Mapper
├── service     AuthService、GradeService、StatisticsService、AppealService、AcademicService
├── controller  AuthController、DashboardController、AcademicController、
│               GradeController、StatisticsController、AppealController
└── dto         Requests
```

统一响应 `Result<T>` 为 `{code, message, data}`，业务异常由全局异常处理器转为对应状态码。认证流程：登录校验 BCrypt 密码 → 签发 JWT（含 userId、role、realName）→ `AuthInterceptor` 解析请求头 `Authorization: Bearer xxx` 写入 `AuthContext` → 各 Service 按当前用户角色决定数据范围，如教师只能访问自己的教学班、学生只能查自己的成绩。

成绩核算的核心逻辑：

```java
double total;
if (req.labScore() != null) {
    total = regular * 0.3 + midterm * 0.2 + finalScore * 0.4 + req.labScore() * 0.1;
} else {
    total = regular * 0.3 + midterm * 0.2 + finalScore * 0.5;
}
total = Math.round(total * 10) / 10.0;
// 按 90/85/80/75/70/65/60 换算绩点与等级
```

主要接口：`/api/auth/*`（登录、当前用户）、`/api/dashboard`、`/api/meta`、`/api/academic/{resource}`（院系/专业/班级/教师/学生/课程/学期/教学班 CRUD）、`/api/grades`（查询、录入、提交、复核、导出 CSV）、`/api/statistics/*`、`/api/transcript`、`/api/appeals`、`/api/enrollments`、`/api/logs`。

**我**：

`mvn package` 报错：`EnrollmentMapper.countSearch` 参数个数不匹配。

**AI**：

Mapper 方法的 `@Select`  SQL 里用了 6 个条件参数，但方法签名少声明了一个 `keyword`。补上参数并同步 Service 调用处即可，重新编译通过，产出 `university-grade-system-1.0.0.jar`。

---

## 第 5 轮：前端实现

**我**：

前端要做哪些页面？想要现代教务系统的风格，还要响应式。

**AI**：

共 10 个视图：

| 视图 | 功能 |
|---|---|
| Login | 登录页，三类演示账号一键填充 |
| Dashboard | 角色化工作台：统计卡片 + ECharts 图表 + 待办 |
| Grades | 成绩管理：多条件筛选、录入（实时预估总评）、批量提交、复核、导出 CSV |
| Statistics | 统计分析：分数段分布、学期均分趋势、班级对比、课程不及格率、审核状态饼图 |
| Transcript | 学生成绩单、GPA 与班级排名，支持浏览器打印 |
| Enrollments | 选课名单查询与维护 |
| Appeals | 成绩复核申请与处理 |
| AcademicData | 基础数据九标签页 CRUD |
| Logs | 操作日志 |
| Profile | 个人中心 |

布局采用深蓝侧边栏 + 浅色卡片内容区，侧栏可折叠，窄屏自动收起为抽屉；路由按角色做守卫，未登录跳转登录页；Axios 统一封装 token 注入与 401 处理。

**我**：

构建过了吗？

**AI**：

`npm install && npm run build` 通过，生成 15 个页面资源块。

---

## 第 6 轮：接口联调与问题修复

**我**：

接口联调发现三个问题：统计接口 500、学生工作台 500、教师账号能看到别的老师的教学班。帮我排查下。

**AI**：

已逐一定位并修复：

1. **统计接口 500**：MyBatis 注解 SQL 里把小于号写成了 `&lt;`，但注解方式不经过 XML 解析，被原样发给 MySQL 导致语法错误。改为原生 `<` 与 `>` 后恢复。
2. **学生工作台 500**：`GradeAppealMapper` 联表查询教师姓名时写了 `h.name`，教师表实际字段是 `real_name`。改为 `h.real_name AS handler_name`。
3. **教师越权**：`/api/academic/teaching-class` 与 `/api/enrollments` 查询没有强制带上当前教师 ID。在 Service 层根据 `AuthContext` 的角色强制过滤，教师只能读到自己任教的教学班与选课名单。

回归测试结果：管理员、教师、学生三角色的登录、工作台、成绩查询、统计、成绩单、复核、选课、日志等 18 项检查全部通过；「教师录入草稿 → 提交审核 → 管理员复核 → 学生申请复核 → 管理员处理」闭环通过；学生越权调用复核接口返回 403，教师修改已复核成绩被业务规则拒绝。

---

## 第 7 轮：Docker 部署与容器验证

**我**：

Docker 部署怎么配置？

**AI**：

三个服务用一个 `docker-compose.yml` 编排：

- **mysql**：`mysql:8.0`，挂载 `sql/01_schema.sql` 与 `sql/02_test_data.sql` 到 `/docker-entrypoint-initdb.d/`，首次启动自动建库和导入数据，配置健康检查；
- **backend**：多阶段构建（`maven:3.9.11-eclipse-temurin-21` 构建 → `eclipse-temurin:21-jre` 运行），`depends_on: mysql (condition: service_healthy)`；
- **frontend**：`node:22-alpine` 构建 → `nginx:1.27-alpine` 托管，Nginx 配置 SPA 的 `try_files` 回退，并把 `/api` 反向代理到 `backend:8080`。

**我**：

我电脑是 Win11 家庭版，WSL 被禁用了，装不了 Docker Desktop，还有别的办法验证三容器吗？

**AI**：

可以用 GitHub Actions 的 `ubuntu-latest` 运行器，它自带 Docker Engine 与 Compose v2，能真实执行 `docker compose up -d --build`。我可以写好工作流：构建并启动三容器 → 等待后端健康检查 → 核对 MySQL 初始化数据量 → 访问前端与 Nginx 反代 → 跑三角色登录与业务闭环的接口脚本。

**我**：

CI 第一轮跑失败了：三个容器都起来了、数据量也对，但 `admin` 登录返回 403「账号已被停用」，本地明明是正常的。

**AI**：

看诊断输出：`HEX(status)` 查出来是 `C3A6C2ADC2A1C2A3...`，也就是「正常」的 UTF-8 字节被按 latin1 又编了一次，变成 `æ­£å¸¸`，所以登录校验判断状态不等于「正常」。

根因是 MySQL 容器首次初始化时客户端连接字符集是 latin1：`01_schema.sql` 之前已经加了 `SET NAMES utf8mb4;`，但 `02_test_data.sql` 是 CRLF 换行，替换文本时没匹配上，所以只有测试数据被双重编码。修复方式是在 `02_test_data.sql` 的 `USE university_grade_db;` 后补上 `SET NAMES utf8mb4;`。

修完重跑 CI 通过：`HEX(status)=E6ADA3E5B8B8`；三容器 Up，MySQL 初始化 266 个账号、1343 条成绩、均分 81.57；前端与 Nginx 反代返回 200；18 项接口与成绩业务闭环全部通过。

---

## 第 8 轮：GitHub 上传

**我**：

帮我把源码传到 GitHub，仓库公开。

**AI**：

需要你在 GitHub 生成一个 Classic Token 给我。第一次生成的令牌缺少 `workflow` 权限，上传 `.github/workflows/docker-verify.yml` 会被拒绝，重新勾选 `repo` 与 `workflow` 即可。上传完成后仓库地址是 `https://github.com/kurisuzxcvbnm/university-grade-system`，`main` 分支，README 里已加 CI 状态徽章，每次推送都会自动跑三容器验证。

---

## 第 9 轮：设计报告与源码打包

**我**：

按老师给的模板把报告写出来，源码压缩包记得小于 2M。

**AI**：

报告已完成，共 26 页：封面（软开244班 / 毛一帆 / 1120245716）、自动目录、需求分析、系统设计（含系统架构图、功能模块图、E-R 图）、系统实现（附 5 张真实运行截图）、系统测试、部署与运行（含 Docker 三容器实测与中文乱码问题分析）、总结与展望、附录，共 13 幅图 9 张表，宋体小四、20 磅行距。

源码包 `大学成绩管理系统_源代码.zip` 共 85 个文件、约 0.15 MB，已排除 `target/`、`node_modules/`、`dist/`、`.git/` 等目录，包含 `sql/` 建表与测试数据脚本、`docs/AI_USAGE.md` 与 `docs/AI_CONVERSATION.md`。

---

## 第 10 轮：答辩准备

**我**：

答辩老师可能会问什么？帮我列几个问题。

**AI**：

常见问题与回答要点：

1. **为什么用 MyBatis 不用 JPA？** 教务查询条件多、统计 SQL 复杂，MyBatis 对 SQL 控制更直接，注解方式代码量也少。
2. **JWT 放在哪里、如何防越权？** 前端放在 `localStorage`，每次请求放 `Authorization` 头；后端拦截器统一解析，Service 层按角色强制附加数据范围条件，不能只靠前端隐藏菜单。
3. **成绩为什么分草稿/已提交/已复核？** 对应录入、送审、归档三个业务环节，保证成绩审核留痕与可追溯。
4. **成绩的绩点和 GPA 怎么算？** 按 4.0 制分段换算，学分绩点 = 绩点 × 学分，GPA = 总学分绩点 ÷ 总学分。
5. **数据库索引怎么设计的？** 账号、学号、工号、课程编码唯一索引；成绩表 `(teaching_class_id, student_id)` 唯一索引；常用查询条件（教学班、学期、课程）建普通索引。
6. **Docker 三容器怎么保证启动顺序？** MySQL 健康检查 + `depends_on` 条件，后端等数据库健康后再启动，前端通过 Nginx 反代访问后端。
7. **容器初始化时中文乱码怎么排查的？** 用 `HEX()` 对比字段字节确认双重编码，定位到初始化客户端字符集，SQL 文件开头统一加 `SET NAMES utf8mb4;`。
8. **测试怎么做的？** 本地 MySQL 导入全量数据 + 18 项接口与业务闭环脚本 + GitHub Actions 上三容器实机验证。

**我**：

整理得很清楚，我按这个去准备。谢谢！

**AI**：

不客气，祝答辩顺利。如果演示时要启动系统，直接双击根目录的 `一键启动.bat`，会自动拉起 MySQL、后端和前端并打开页面。
