# 与 AI 的对话记录

> **AI 工具**：WorkBuddy 桌面端 AI 助手
> **使用模型**：DeepSeek-V4.1-Flash
> **使用日期**：2026 年 12 月 28 日
> **说明**：以下按时间顺序整理本次课程设计中与 AI 的对话，用户指令保留原意（个别重复消息合并），AI 侧为执行与回复摘要，省略工具调用的中间输出。完整内容以实际会话为准。

---

## 对话 1：任务下达与模板解析

**用户**：

> @"C:/Users/34459/OneDrive/Desktop/java/Java Web课程设计报告模板 .docx" 要求：
> 一、题目（每人选择一个题目独立完成）1、大学成绩管理系统 2、计算机学科在线作业系统
> 二、要求 1、使用 Spring Boot 4 + Vue 3 2、系统需适配高校教学场景，满足大学实际业务使用需求 3、需准备足够覆盖核心业务流程的测试数据，包含多角色、多专业、多班级、多课程的全量业务记录，支撑系统各功能场景的演示与验证 4、系统需遵循现代 Web 应用的交互设计规范，具备响应式布局与友好的用户操作体验 5、源代码上传至 Github 6、项目部署在 Docker 中演示
> 三、提交材料 1、项目源代码（SpringBoot 不包含 target，vue 不包含 node_modules，含建表和数据 SQL，压缩包小于 2M）2、设计报告（word）3、若使用 AI，则需要说明使用了何种 AI，用于完成什么功能，并提交与 AI 的对话（markdown 格式）
> 按照我给的模版和要求完成这个大作业，题目选择大学成绩管理系统，若有需要额外安装的工具你随意

**AI**：

读取报告模板并确认结构（封面、目录、引言、需求分析、系统设计、系统实现、系统测试、部署与运行、总结与展望、附录共 10 部分）；检查本机环境发现仅有 JDK 8、无 Maven 与 Docker，于是下载安装 Microsoft OpenJDK 21.0.13.1 与 Maven 3.9.11（期间 JDK 下载任务首次失败，改用镜像地址后成功），并查询 Maven 中央仓库确认 Spring Boot 4.2.1 与 MyBatis Spring Boot Starter 4.1.0 可用。提出整体方案：Spring Boot 4.2.1 + MyBatis 4.1.0 + MySQL 8 + Vue 3 + Vite + Element Plus + ECharts + Docker Compose，覆盖管理员、教师、学生三类角色。

---

## 对话 2：补充个人信息与上传方式

**用户**：

> 第一个我不清楚怎么弄，第二个软开244班毛一帆1120245716

**AI**：

说明 GitHub 上传需要用户本人账号的访问令牌，由 AI 负责推送，用户只需在浏览器中生成令牌并提供；记录报告封面信息为「软开244班 / 毛一帆 / 1120245716」。随后开始创建数据库脚本、后端与前端工程。

---

## 对话 3：数据库设计与后端实现

**用户**：

> 你自己完成，需要什么跟我说

**AI**：

- 设计 13 张业务表：`sys_user`、`department`、`major`、`class_info`、`teacher`、`student`、`course`、`semester`、`teaching_class`、`enrollment`、`grade`、`grade_appeal`、`audit_log`，统一账号表 + 角色字段，BCrypt 加密密码，JWT 鉴权，`AuthInterceptor` 做角色数据隔离。
- 确定成绩规则：有实验时总评 = 平时×30% + 期中×20% + 期末×40% + 实验×10%；无实验时 = 平时×30% + 期中×20% + 期末×50%；4.0 制绩点（90→4.0、85→3.7、80→3.0、75→2.7、70→2.0、65→1.7、60→1.0）；状态流转 草稿 → 已提交 → 已复核。
- 生成 13 个实体类、13 个注解式 Mapper、5 个 Service（认证、成绩、统计、教务、复核）、5 个 Controller、统一 `Result<T>` 与全局异常处理。
- 修复编译错误（`EnrollmentMapper.countSearch` 参数个数不匹配），`mvn clean package` 通过，产出 jar。

---

## 对话 4：全量测试数据生成与导入验证

**AI**：

用 Java BCrypt 生成密码 `123456` 的哈希，编写确定性数据生成脚本，产出 `sql/01_schema.sql`（13 张表）与 `sql/02_test_data.sql`（约 420 KB）：4 院系、8 专业、16 班级、24 教师、240 学生、30 课程、3 学期、48 教学班、266 账号、1343 选课、1343 成绩、12 复核申请、20 操作日志。初始化本地 MySQL 8.0.44 实例并导入，修复生成脚本中部分字符串未加引号导致的 `ERROR 1064`，导入后核对：`users=266, students=240, grades=1343, appeals=12, avg_score=81.57`。

---

## 对话 5：Vue 3 前端实现

**AI**：

搭建 Vite + Vue 3 + Pinia + Vue Router + Element Plus + ECharts 前端，实现 10 个视图：登录（三角色演示账号一键填充）、响应式主布局（侧栏可折叠、移动端适配）、角色化工作台、成绩管理（筛选/录入/批量提交/复核/导出 CSV）、统计分析（4 类图表与排名）、成绩单与 GPA 班级排名（支持打印）、选课管理、成绩复核申请、基础数据九标签 CRUD、操作日志、个人中心。`npm install && npm run build` 构建成功。

---

## 对话 6：接口联调与问题修复

**AI**：

启动后端进行 18 项核心 API 与业务闭环验证，定位并修复 3 处问题：

1. MyBatis 静态 `@Select` 中误写 `&lt;`/`&gt;`，改为原生 `<`/`>`，解决统计接口 500；
2. `GradeAppealMapper` 中 `h.name` 应为 `h.real_name`，解决学生工作台 500；
3. `/academic/teaching-class` 与 `/enrollments` 未做教师范围隔离，补充按教师 ID 强制过滤。

验证结果：三角色登录、工作台、成绩查询、统计、成绩单、复核、选课、日志等 18 项检查全部通过；「教师录入草稿 → 提交审核 → 管理员复核 → 学生发起复核申请」闭环通过；学生越权复核返回 403，教师修改已复核成绩被业务规则拒绝。

---

## 对话 7：报告撰写与源码打包

**用户**：

> 我不是已经把网站打开了吗

**AI**：

对用户已打开的本地演示站点进行截图（登录页、管理员工作台、成绩管理、统计分析、学生成绩单 5 张真实运行截图），生成系统架构图、功能模块图、E-R 图，按模板撰写 26 页课程设计报告并套版（封面、自动目录、13 图 9 表），同时将源码排除 `target/`、`node_modules/`、`dist/` 后打包为小于 2M 的 `大学成绩管理系统_源代码.zip`。

---

## 对话 8：GitHub 上传与令牌权限处理

**用户**：

> （在浏览器登录 GitHub 后提供访问令牌）

**AI**：

首次使用令牌调用接口时发现缺少 `workflow` 权限无法上传 `.github/workflows/docker-verify.yml`，引导用户在 GitHub 设置中重新生成带 `repo + workflow` 权限的 Classic Token；当时 `github.com` 网页与 Git HTTPS 端口连接不稳定，改用 `api.github.com` Git Data API 上传全部文件至公开仓库 `https://github.com/kurisuzxcvbnm/university-grade-system`（账号 `kurisuzxcvbnm`，`main` 分支），并将仓库地址写入报告 6.1 节。

---

## 对话 9：Docker 三容器实机验证

**用户**：

> 把 docker 三容器启动也实机验证一下

**AI**：

检查本机为 Windows 11 家庭版，无 WSL/Hyper-V，无法安装 Docker Desktop。

**用户**：

> wsl 被禁用了，还有别的办法直接装 Docker 吗

**AI**：

给出两种可行路径：① 使用带 Docker 的云主机或同学电脑执行 `docker compose up -d --build`；② 利用 GitHub Actions 的 `ubuntu-latest` 运行器（自带 Docker Engine 与 Compose v2）真实执行三容器启动与验证。采用方案 ②，新增 `.github/workflows/docker-verify.yml` 与 `scripts/api_e2e_check.py`。

**首轮 CI 失败与修复**：

- 现象：三个容器均正常启动、数据量正确，但 `admin` 登录返回 403「账号已被停用」。
- 排查：查询 `HEX(status)` 发现容器内中文字段值被双重编码为 `æ­£å¸¸`（即「正常」的 UTF-8 字节被按 latin1 再次编码）。
- 根因：`01_schema.sql` 已补 `SET NAMES utf8mb4;`，但 `02_test_data.sql` 是 CRLF 换行，字符串替换未命中。
- 修复：在 `02_test_data.sql` 的 `USE university_grade_db;\r\n` 之后插入 `SET NAMES utf8mb4;`。
- 复测结果：Actions 运行 success，`HEX(status)` 恢复为 `E6ADA3E5B8B8`；三容器 Up，MySQL 导入 266 账号 / 1343 成绩 / 均分 81.57，前端与 Nginx 反代返回 200，18 项接口与业务闭环全部通过。将问题与验证结果补写进报告第 6 章并更新目录页码。

---

## 对话 10：运行方式与收尾

**用户**：

> 怎么运行

**AI**：

说明三个服务当时已在运行，可直接访问 `http://localhost:5173`；并编写本地一键启动脚本 `一键启动.bat`（依次检测/启动 MySQL 3306、后端 8080、前端 5173，就绪后自动打开浏览器），实测输出正常。

**用户**：

> 脚本在哪里

**AI**：

给出脚本路径 `C:\Users\34459\WorkBuddy\2026-12-28-14-01-15\一键启动.bat`，并在资源管理器中定位该文件。

**用户**：

> 现在全部停止，任务结束

**AI**：

用 `mysqladmin shutdown` 优雅关闭 MySQL，结束后端与前端进程树，确认 3306/8080/5173 端口全部释放、无残留进程。

---

## 对话 11：AI 使用说明与对话记录归档

**用户**：

> 使用AI，则需要说明使用了何种AI，用于完成什么功能，并提交与AI的对话（markdown格式）

**AI**：

核对并修正 `docs/AI_USAGE.md`（明确 AI 工具为 WorkBuddy、底层模型为 DeepSeek-V4.1-Flash，按阶段列出完成的功能与验证方式）与本文件 `docs/AI_CONVERSATION.md`（补齐 GitHub 上传、Docker 验证、运行收尾等对话），同时在工作区根目录输出独立提交用的 `AI使用说明.md` 与 `与AI的对话记录.md`。
