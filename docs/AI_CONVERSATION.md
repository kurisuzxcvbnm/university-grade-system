# 与 AI 的对话记录（Markdown 整理版）

> 说明：以下为本次课程设计过程中与 WorkBuddy AI 助手（腾讯混元 Hy 大模型）的关键对话整理，按时间顺序摘录用户指令与 AI 主要执行/回复内容，省略重复的工具执行细节。

---

## 对话 1：任务下达与模板解析

**用户**：
> @"C:/Users/34459/OneDrive/Desktop/java/Java Web课程设计报告模板 .docx" 要求：
> 一、题目（每人选择一个题目独立完成）1、大学成绩管理系统 2、计算机学科在线作业系统
> 二、要求 1、使用Spring Boot 4 + Vue 3 2、系统需适配高校教学场景，满足大学实际业务使用需求 3、需准备足够覆盖核心业务流程的测试数据，包含多角色、多专业、多班级、多课程的全量业务记录，支撑系统各功能场景的演示与验证 4、系统需遵循现代Web应用的交互设计规范，具备响应式布局与友好的用户操作体验 5、源代码上传至Github 6、项目部署在Docker中演示
> 三、提交材料 1、项目源代码（SpringBoot不包含target，vue不包含node_modules，含建表和数据SQL，压缩包小于2M）2、设计报告(word) 3、若使用AI，则需要说明使用了何种AI，用于完成什么功能，并提交与AI的对话(markdown格式)
> 按照我给的模版和要求完成这个大作业，题目选择大学成绩管理系统，若有需要额外安装的工具你随意

**AI**：
先读取模板结构，确认报告包含封面、目录、引言、需求分析、系统设计、系统实现、系统测试、部署与运行说明、总结与展望、附录共 10 个部分；检查本机环境发现仅有 JDK 8、无 Maven 与 Docker，随后下载安装 JDK 21（Microsoft OpenJDK 21.0.13.1）与 Maven 3.9.11，并确认 Maven 中央仓库中 Spring Boot 4.2.1 与 MyBatis Spring Boot Starter 4.1.0 可用。建议选择「大学成绩管理系统」，采用 Spring Boot 4.2.1 + MyBatis 4.1.0 + Vue 3 + MySQL 8 + Docker Compose 方案。

**用户补充**：
> GitHub 上传方式：我提供 Token；报告封面信息：我现在提供（随后在对话中补充具体凭据与个人信息）

**AI**：
先完成本地项目与报告，待用户提供 GitHub Token 与个人封面信息后完成推送与封面填写。

---

## 对话 2：后端架构与数据库设计

**AI（执行摘要）**：
按高校教务业务设计 13 张数据表：`sys_user`、`department`、`major`、`teacher`、`class_info`、`student`、`course`、`semester`、`teaching_class`、`enrollment`、`grade`、`grade_appeal`、`audit_log`。采用统一账号表 + 角色字段实现三类角色登录，BCrypt 加密密码 + JWT 鉴权 + `AuthInterceptor` 做角色数据隔离。

成绩核算规则：
- 有实验成绩：`平时×30% + 期中×20% + 期末×40% + 实验×10%`
- 无实验成绩：`平时×30% + 期中×20% + 期末×50%`
- 对应 4.0 制绩点、学分绩点与等级，成绩状态流转为 `草稿 → 已提交 → 已复核`。

创建 13 个实体类、13 个 Mapper 接口（注解式 SQL + 动态 `<script>` 条件查询）、5 个 Service、5 个 Controller、统一 `Result<T>` 响应与全局异常处理。

**编译反馈**：
首次 `mvn clean package` 报 `EnrollmentMapper.countSearch` 参数个数不匹配，修正后编译通过，产出 `university-grade-system-1.0.0.jar`。

---

## 对话 3：全量测试数据生成与导入验证

**AI（执行摘要）**：
用 Java BCrypt 生成 `123456` 的哈希 `$2a$10$eUIg...`，编写确定性数据生成脚本产出 `sql/01_schema.sql`（13 表）与 `sql/02_test_data.sql`（419 KB）：
- 4 院系、8 专业、16 班级、24 教师、240 学生、30 课程、3 学期、48 教学班
- 266 账号、1343 选课、1343 成绩、12 复核申请、20 操作日志

初始化本地 MySQL 8.0.44 实例并导入，发现生成脚本部分字符串未加引号导致 `ERROR 1064`，修正引号处理后导入成功，核对结果：`users=266, students=240, grades=1343, appeals=12, avg_score=81.57`。

---

## 对话 4：Vue 3 前端实现

**AI（执行摘要）**：
搭建 Vite + Vue 3 + Pinia + Vue Router + Element Plus + ECharts 前端，实现：
- 登录页（角色一键填充演示账号）、响应式主布局（侧栏折叠、移动端自适应）
- 角色化工作台、成绩管理（筛选/录入/批量提交/复核/导出 CSV）、成绩统计（4 类图表 + 排名）
- 成绩单与 GPA 班级排名（支持打印）、选课管理、成绩复核申请、基础数据九标签 CRUD、操作日志、个人中心

`npm install && npm run build` 构建成功，生成 15 个页面资源块。

---

## 对话 5：接口联调与问题修复

**AI（执行摘要）**：
启动后端进行 18 项核心 API 与业务闭环验证，定位并修复 3 处问题：
1. MyBatis 静态 `@Select` 中 `&lt;` 未被 XML 解析，改为原生 `<` / `>`，解决统计接口 500；
2. `GradeAppealMapper` 中 `h.name` 应为 `h.real_name`，解决学生工作台 500；
3. 教师端 `/academic/teaching-class` 与 `/enrollments` 未做教师范围隔离，补充按教师 ID 强制过滤。

最终验证结果：管理员/教师/学生三类角色的登录、工作台、成绩查询、统计、成绩单、复核、选课、日志等 18 项检查全部通过；「教师录入草稿 → 提交审核 → 管理员复核 → 学生发起复核申请」闭环通过；学生越权复核返回 403，教师修改已复核成绩被业务规则拒绝。

---

## 对话 6：Docker 部署配置与交付说明

**AI（执行摘要）**：
编写 `backend/Dockerfile`（maven:3.9.11-eclipse-temurin-21 多阶段构建）、`frontend/Dockerfile`（node:22-alpine 构建 + nginx:1.27-alpine 托管）、`frontend/nginx.conf`（SPA 路由回退 + `/api` 反向代理）与 `docker-compose.yml`（MySQL 8.0 自动执行 SQL 初始化 + backend + frontend 三服务编排），补充 README、`.gitignore`、AI 使用说明与本报告。

**用户**：
> 请按模板完成设计报告并打包源码压缩包（小于 2M）

**AI**：
按模板套版生成《Java Web应用》课程设计报告 `.docx`，并整理源码目录（排除 `target/`、`node_modules/`、`dist/`）打包为小于 2M 的压缩包。
