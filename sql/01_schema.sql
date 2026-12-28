-- =====================================================================
-- 大学成绩管理系统 - 数据库建表脚本 (MySQL 8.0 / utf8mb4)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS university_grade_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE university_grade_db;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS grade_appeal;
DROP TABLE IF EXISTS grade;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS teaching_class;
DROP TABLE IF EXISTS semester;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS class_info;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 系统用户表（统一登录：管理员 / 教师 / 学生）
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    real_name   VARCHAR(50)  NOT NULL COMMENT '姓名',
    role        VARCHAR(20)  NOT NULL COMMENT 'ADMIN/TEACHER/STUDENT',
    phone       VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    status      VARCHAR(20)  DEFAULT '正常' COMMENT '正常/停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 2. 院系表
CREATE TABLE department (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(20) NOT NULL UNIQUE COMMENT '院系代码',
    name        VARCHAR(60) NOT NULL COMMENT '院系名称',
    dean        VARCHAR(40) DEFAULT NULL COMMENT '院长',
    office      VARCHAR(60) DEFAULT NULL COMMENT '办公地点',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='院系表';

-- 3. 专业表
CREATE TABLE major (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(20) NOT NULL UNIQUE COMMENT '专业代码',
    name           VARCHAR(60) NOT NULL COMMENT '专业名称',
    department_id  BIGINT NOT NULL COMMENT '所属院系',
    degree         VARCHAR(30) DEFAULT '工学学士' COMMENT '授予学位',
    duration_years INT DEFAULT 4 COMMENT '学制（年）',
    CONSTRAINT fk_major_dept FOREIGN KEY (department_id) REFERENCES department(id),
    INDEX idx_major_dept (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- 4. 教师表
CREATE TABLE teacher (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_no    VARCHAR(20) NOT NULL UNIQUE COMMENT '工号',
    name          VARCHAR(40) NOT NULL COMMENT '姓名',
    gender        VARCHAR(10) DEFAULT '男',
    title         VARCHAR(20) DEFAULT '讲师' COMMENT '职称',
    department_id BIGINT NOT NULL COMMENT '所属院系',
    phone         VARCHAR(30),
    email         VARCHAR(100),
    user_id       BIGINT DEFAULT NULL COMMENT '关联登录账号',
    CONSTRAINT fk_teacher_dept FOREIGN KEY (department_id) REFERENCES department(id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_teacher_dept (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师档案表';

-- 5. 行政班级表
CREATE TABLE class_info (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    code            VARCHAR(30) NOT NULL UNIQUE COMMENT '班级代码',
    name            VARCHAR(60) NOT NULL COMMENT '班级名称',
    major_id        BIGINT NOT NULL COMMENT '所属专业',
    grade           INT NOT NULL COMMENT '入学年级',
    class_size      INT DEFAULT 30 COMMENT '班级核定人数',
    head_teacher_id BIGINT DEFAULT NULL COMMENT '班主任',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major(id),
    CONSTRAINT fk_class_teacher FOREIGN KEY (head_teacher_id) REFERENCES teacher(id),
    INDEX idx_class_major (major_id),
    INDEX idx_class_grade (grade)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行政班级表';

-- 6. 学生表
CREATE TABLE student (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no      VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name            VARCHAR(40) NOT NULL COMMENT '姓名',
    gender          VARCHAR(10) DEFAULT '男',
    birthday        VARCHAR(20) DEFAULT NULL COMMENT '出生日期',
    class_id        BIGINT NOT NULL COMMENT '所属行政班',
    major_id        BIGINT NOT NULL COMMENT '所属专业',
    department_id   BIGINT NOT NULL COMMENT '所属院系',
    enrollment_year INT NOT NULL COMMENT '入学年份',
    phone           VARCHAR(30),
    email           VARCHAR(100),
    status          VARCHAR(20) DEFAULT '在读' COMMENT '在读/休学/毕业',
    user_id         BIGINT DEFAULT NULL COMMENT '关联登录账号',
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info(id),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major(id),
    CONSTRAINT fk_student_dept FOREIGN KEY (department_id) REFERENCES department(id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_student_class (class_id),
    INDEX idx_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生档案表';

-- 7. 课程表
CREATE TABLE course (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20) NOT NULL UNIQUE COMMENT '课程代码',
    name          VARCHAR(80) NOT NULL COMMENT '课程名称',
    credits       DECIMAL(3,1) NOT NULL COMMENT '学分',
    hours         INT NOT NULL COMMENT '总学时',
    theory_hours  INT DEFAULT 0 COMMENT '理论学时',
    lab_hours     INT DEFAULT 0 COMMENT '实验学时',
    course_type   VARCHAR(20) DEFAULT '必修' COMMENT '必修/选修/实践',
    department_id BIGINT NOT NULL COMMENT '开课院系',
    teacher_id    BIGINT DEFAULT NULL COMMENT '课程负责人',
    description   VARCHAR(300) DEFAULT NULL COMMENT '课程简介',
    CONSTRAINT fk_course_dept FOREIGN KEY (department_id) REFERENCES department(id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

-- 8. 学期表
CREATE TABLE semester (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(20) NOT NULL UNIQUE COMMENT '学期代码',
    name       VARCHAR(40) NOT NULL COMMENT '学期名称',
    start_date VARCHAR(20) DEFAULT NULL,
    end_date   VARCHAR(20) DEFAULT NULL,
    is_current TINYINT DEFAULT 0 COMMENT '是否当前学期'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

-- 9. 开课/教学班表
CREATE TABLE teaching_class (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(30) NOT NULL UNIQUE COMMENT '教学班代码',
    course_id        BIGINT NOT NULL COMMENT '课程',
    teacher_id       BIGINT NOT NULL COMMENT '任课教师',
    semester_id      BIGINT NOT NULL COMMENT '学期',
    class_time       VARCHAR(60) DEFAULT NULL COMMENT '上课时间',
    location         VARCHAR(60) DEFAULT NULL COMMENT '上课地点',
    capacity         INT DEFAULT 40 COMMENT '容量',
    week_range       VARCHAR(30) DEFAULT '1-16周' COMMENT '上课周次',
    target_class_ids VARCHAR(200) DEFAULT NULL COMMENT '面向行政班ID列表',
    CONSTRAINT fk_tc_course FOREIGN KEY (course_id) REFERENCES course(id),
    CONSTRAINT fk_tc_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id),
    CONSTRAINT fk_tc_semester FOREIGN KEY (semester_id) REFERENCES semester(id),
    INDEX idx_tc_semester (semester_id),
    INDEX idx_tc_teacher (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='开课教学班表';

-- 10. 选课表
CREATE TABLE enrollment (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    teaching_class_id BIGINT NOT NULL COMMENT '教学班',
    student_id       BIGINT NOT NULL COMMENT '学生',
    semester_id      BIGINT NOT NULL COMMENT '学期',
    enroll_time      DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    status           VARCHAR(20) DEFAULT '正常' COMMENT '正常/退选',
    CONSTRAINT fk_en_tc FOREIGN KEY (teaching_class_id) REFERENCES teaching_class(id),
    CONSTRAINT fk_en_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_en_semester FOREIGN KEY (semester_id) REFERENCES semester(id),
    UNIQUE KEY uk_enroll (teaching_class_id, student_id),
    INDEX idx_en_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生选课表';

-- 11. 成绩表
CREATE TABLE grade (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id     BIGINT NOT NULL COMMENT '选课记录',
    teaching_class_id BIGINT NOT NULL COMMENT '教学班',
    student_id        BIGINT NOT NULL COMMENT '学生',
    course_id         BIGINT NOT NULL COMMENT '课程',
    semester_id       BIGINT NOT NULL COMMENT '学期',
    regular_score     DECIMAL(5,1) DEFAULT 0 COMMENT '平时成绩(30%)',
    midterm_score     DECIMAL(5,1) DEFAULT 0 COMMENT '期中成绩(20%)',
    final_score       DECIMAL(5,1) NOT NULL COMMENT '期末成绩(40%/50%)',
    lab_score         DECIMAL(5,1) DEFAULT NULL COMMENT '实验成绩(10%)',
    total_score       DECIMAL(5,1) NOT NULL COMMENT '总评成绩',
    grade_point       DECIMAL(3,1) NOT NULL COMMENT '课程绩点',
    credit_point      DECIMAL(5,2) NOT NULL COMMENT '学分绩点',
    letter_grade      VARCHAR(20) NOT NULL COMMENT '等级',
    pass_status       VARCHAR(20) NOT NULL COMMENT '通过/不通过',
    status            VARCHAR(20) DEFAULT '草稿' COMMENT '草稿/已提交/已复核',
    recorded_by       BIGINT DEFAULT NULL COMMENT '录入人',
    recorded_at       VARCHAR(30) DEFAULT NULL COMMENT '录入时间',
    submitted_at      VARCHAR(30) DEFAULT NULL COMMENT '提交时间',
    reviewed_by       BIGINT DEFAULT NULL COMMENT '复核人',
    reviewed_at       VARCHAR(30) DEFAULT NULL COMMENT '复核时间',
    remark            VARCHAR(200) DEFAULT NULL COMMENT '备注',
    CONSTRAINT fk_gr_en FOREIGN KEY (enrollment_id) REFERENCES enrollment(id),
    CONSTRAINT fk_gr_tc FOREIGN KEY (teaching_class_id) REFERENCES teaching_class(id),
    CONSTRAINT fk_gr_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_gr_course FOREIGN KEY (course_id) REFERENCES course(id),
    CONSTRAINT fk_gr_semester FOREIGN KEY (semester_id) REFERENCES semester(id),
    UNIQUE KEY uk_grade (teaching_class_id, student_id),
    INDEX idx_gr_student (student_id),
    INDEX idx_gr_semester (semester_id),
    INDEX idx_gr_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 12. 成绩复核申请表
CREATE TABLE grade_appeal (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade_id      BIGINT NOT NULL COMMENT '关联成绩',
    student_id    BIGINT NOT NULL COMMENT '申请人',
    reason        VARCHAR(500) NOT NULL COMMENT '复核理由',
    status        VARCHAR(20) DEFAULT '待处理' COMMENT '待处理/已通过/已驳回',
    handler_id    BIGINT DEFAULT NULL COMMENT '处理人',
    handle_remark VARCHAR(300) DEFAULT NULL COMMENT '处理意见',
    create_time   VARCHAR(30) DEFAULT NULL,
    handle_time   VARCHAR(30) DEFAULT NULL,
    CONSTRAINT fk_ap_grade FOREIGN KEY (grade_id) REFERENCES grade(id),
    CONSTRAINT fk_ap_student FOREIGN KEY (student_id) REFERENCES student(id),
    INDEX idx_ap_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩复核申请表';

-- 13. 操作日志表
CREATE TABLE audit_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id   BIGINT DEFAULT NULL,
    operator_name VARCHAR(50) DEFAULT NULL,
    action        VARCHAR(50) DEFAULT NULL,
    target        VARCHAR(50) DEFAULT NULL,
    detail        VARCHAR(300) DEFAULT NULL,
    create_time   VARCHAR(30) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';
