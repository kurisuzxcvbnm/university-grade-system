package com.example.gradesystem.service;

import com.example.gradesystem.common.BusinessException;
import com.example.gradesystem.config.AuthContext;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.*;
import com.example.gradesystem.mapper.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AcademicService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DepartmentMapper departmentMapper;
    private final MajorMapper majorMapper;
    private final ClassInfoMapper classInfoMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final GradeMapper gradeMapper;
    private final GradeAppealMapper appealMapper;
    private final SysUserMapper userMapper;
    private final AuditLogMapper auditLogMapper;
    private final AuthService authService;

    public AcademicService(DepartmentMapper departmentMapper, MajorMapper majorMapper,
                           ClassInfoMapper classInfoMapper, StudentMapper studentMapper,
                           TeacherMapper teacherMapper, CourseMapper courseMapper,
                           SemesterMapper semesterMapper, TeachingClassMapper teachingClassMapper,
                           EnrollmentMapper enrollmentMapper, GradeMapper gradeMapper,
                           GradeAppealMapper appealMapper, SysUserMapper userMapper,
                           AuditLogMapper auditLogMapper, AuthService authService) {
        this.departmentMapper = departmentMapper;
        this.majorMapper = majorMapper;
        this.classInfoMapper = classInfoMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.semesterMapper = semesterMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.gradeMapper = gradeMapper;
        this.appealMapper = appealMapper;
        this.userMapper = userMapper;
        this.auditLogMapper = auditLogMapper;
        this.authService = authService;
    }

    public void requireAdmin() {
        if (!"ADMIN".equals(AuthContext.requireRole())) {
            throw new BusinessException(403, "仅教务管理员可执行此操作");
        }
    }

    public Map<String, Object> meta() {
        Map<String, Object> m = new HashMap<>();
        m.put("departments", departmentMapper.listAll());
        m.put("majors", majorMapper.listAll());
        m.put("classes", classInfoMapper.listAll());
        m.put("teachers", teacherMapper.listAll());
        m.put("students", studentMapper.listAll());
        m.put("courses", courseMapper.listAll());
        m.put("semesters", semesterMapper.listAll());
        m.put("currentSemester", semesterMapper.findCurrent());
        return m;
    }

    public Map<String, Object> dashboard() {
        String role = AuthContext.requireRole();
        Map<String, Object> res = new HashMap<>();
        res.put("role", role);
        if ("ADMIN".equals(role)) {
            Map<String, Object> s = gradeMapper.overallSummary();
            res.put("studentCount", studentMapper.countSearch(null, null, null, null, null));
            res.put("teacherCount", teacherMapper.listAll().size());
            res.put("courseCount", courseMapper.listAll().size());
            res.put("teachingClassCount", teachingClassMapper.search(null, null, null, null).size());
            res.put("gradeCount", s.get("total"));
            res.put("avgScore", s.get("avg_score") == null ? 0 : Math.round(toDouble(s.get("avg_score")) * 100) / 100.0);
            res.put("failCount", toLong(s.get("fail_count")));
            res.put("passRate", toLong(s.get("total")) == 0 ? 0 :
                    Math.round((toLong(s.get("total")) - toLong(s.get("fail_count"))) * 10000.0 / toLong(s.get("total"))) / 100.0);
            res.put("pendingAppeals", appealMapper.countPending());
            res.put("statusCounts", gradeMapper.countByStatus());
            res.put("distribution", gradeMapper.scoreDistribution());
            res.put("bySemester", gradeMapper.statisticsBySemester());
            res.put("topStudents", gradeMapper.topStudents(8));
            res.put("recentLogs", auditLogMapper.listRecent(8));
        } else if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            if (tea == null) throw new BusinessException("未关联教师档案");
            List<Map<String, Object>> tcs = teachingClassMapper.search(null, tea.getId(), null, null);
            List<Map<String, Object>> myGrades = gradeMapper.search(null, null, null, null, null, null,
                    null, tea.getId(), null, null, null, null, null, 0, 10000);
            long draft = myGrades.stream().filter(g -> "草稿".equals(g.get("status"))).count();
            long submitted = myGrades.stream().filter(g -> "已提交".equals(g.get("status"))).count();
            long reviewed = myGrades.stream().filter(g -> "已复核".equals(g.get("status"))).count();
            res.put("teacher", tea);
            res.put("teachingClassCount", tcs.size());
            res.put("studentCount", tcs.stream().mapToLong(t -> toLong(t.get("enrolled_count"))).sum());
            res.put("gradeCount", myGrades.size());
            res.put("draftCount", draft);
            res.put("submittedCount", submitted);
            res.put("reviewedCount", reviewed);
            res.put("teachingClasses", tcs);
            res.put("statusCounts", gradeMapper.countByStatus());
            res.put("pendingAppeals", appealMapper.countPending());
        } else {
            var stu = studentMapper.findByUserId(AuthContext.requireUserId());
            if (stu == null) throw new BusinessException("未关联学生档案");
            List<Map<String, Object>> grades = gradeMapper.search(null, null, null, null, null, null,
                    stu.getId(), null, null, null, null, null, null, 0, 1000);
            double cp = 0, cr = 0;
            for (Map<String, Object> g : grades) {
                if ("已复核".equals(g.get("status"))) {
                    cp += toDouble(g.get("credit_point"));
                    cr += toDouble(g.get("credits"));
                }
            }
            res.put("student", studentMapper.findDetailById(stu.getId()));
            res.put("courseCount", grades.size());
            res.put("gpa", cr == 0 ? 0 : Math.round(cp / cr * 100) / 100.0);
            res.put("totalCredits", cr);
            res.put("semesters", gradeMapper.studentSemesterSummary(stu.getId()));
            res.put("recentGrades", grades.size() > 8 ? grades.subList(0, 8) : grades);
            res.put("pendingAppeals", appealMapper.search(null, stu.getId(), null).size());
        }
        return res;
    }

    public Object list(String resource, Map<String, Object> params) {
        int page = parseInt(params.get("page"), 1);
        int size = Math.min(parseInt(params.get("size"), 20), 500);
        int offset = Math.max(page - 1, 0) * size;
        String keyword = str(params.get("keyword"));
        switch (resource) {
            case "department": return departmentMapper.listAll();
            case "major": return majorMapper.listAll();
            case "class": return classInfoMapper.listAll();
            case "teacher": return teacherMapper.listAll();
            case "course": return courseMapper.listAll();
            case "semester": return semesterMapper.listAll();
            case "teaching-class": {
                Long teacherId = longVal(params.get("teacherId"));
                if ("TEACHER".equals(AuthContext.requireRole())) {
                    var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
                    teacherId = tea == null ? -1L : tea.getId();
                }
                return teachingClassMapper.search(longVal(params.get("semesterId")), teacherId,
                        longVal(params.get("courseId")), keyword);
            }
            case "student": {
                Map<String, Object> r = new HashMap<>();
                r.put("list", studentMapper.search(longVal(params.get("classId")), longVal(params.get("majorId")),
                        longVal(params.get("departmentId")), str(params.get("status")), keyword, offset, size));
                r.put("total", studentMapper.countSearch(longVal(params.get("classId")), longVal(params.get("majorId")),
                        longVal(params.get("departmentId")), str(params.get("status")), keyword));
                return r;
            }
            case "user": {
                Map<String, Object> r = new HashMap<>();
                r.put("list", userMapper.search(str(params.get("role")), keyword, offset, size));
                r.put("total", userMapper.countSearch(str(params.get("role")), keyword));
                return r;
            }
            default: throw new BusinessException("未知资源类型：" + resource);
        }
    }

    @Transactional
    public Object save(String resource, Map<String, Object> body) {
        requireAdmin();
        try {
            switch (resource) {
                case "department": return savePojo(body, Department.class, departmentMapper::insert, departmentMapper::update);
                case "major": return savePojo(body, Major.class, majorMapper::insert, majorMapper::update);
                case "class": return savePojo(body, ClassInfo.class, classInfoMapper::insert, classInfoMapper::update);
                case "teacher": {
                    Teacher t = savePojo(body, Teacher.class, teacherMapper::insert, teacherMapper::update);
                    ensureUser(t.getTeacherNo(), t.getName(), "TEACHER", t.getPhone(), t.getEmail(), body);
                    return t;
                }
                case "student": {
                    Student s = savePojo(body, Student.class, studentMapper::insert, studentMapper::update);
                    ensureUser(s.getStudentNo(), s.getName(), "STUDENT", s.getPhone(), s.getEmail(), body);
                    return s;
                }
                case "course": return savePojo(body, Course.class, courseMapper::insert, courseMapper::update);
                case "semester": return savePojo(body, Semester.class, semesterMapper::insert, semesterMapper::update);
                case "teaching-class": return savePojo(body, TeachingClass.class, teachingClassMapper::insert, teachingClassMapper::update);
                case "user": {
                    SysUser u = new SysUser();
                    fill(u, body);
                    if (u.getId() == null) {
                        if (u.getUsername() == null || u.getPassword() == null) {
                            throw new BusinessException("用户名和密码不能为空");
                        }
                        if (userMapper.findByUsername(u.getUsername()) != null) throw new BusinessException("用户名已存在");
                        u.setPassword(authService.encodePassword(u.getPassword()));
                        if (u.getStatus() == null) u.setStatus("正常");
                        userMapper.insert(u);
                    } else {
                        SysUser old = userMapper.findById(u.getId());
                        if (old == null) throw new BusinessException("用户不存在");
                        u.setUsername(old.getUsername());
                        u.setPassword(body.get("password") != null && !body.get("password").toString().isBlank()
                                ? authService.encodePassword(body.get("password").toString()) : old.getPassword());
                        userMapper.updatePassword(u.getId(), u.getPassword());
                        userMapper.updateStatus(u.getId(), u.getStatus() == null ? old.getStatus() : u.getStatus());
                        u.setRealName(u.getRealName() == null ? old.getRealName() : u.getRealName());
                        u.setRole(u.getRole() == null ? old.getRole() : u.getRole());
                        u.setPhone(u.getPhone() == null ? old.getPhone() : u.getPhone());
                        u.setEmail(u.getEmail() == null ? old.getEmail() : u.getEmail());
                        userMapper.updateProfile(u);
                    }
                    authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "保存用户", "sys_user", u.getUsername());
                    return Map.of("id", u.getId(), "username", u.getUsername());
                }
                default: throw new BusinessException("未知资源类型：" + resource);
            }
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("保存失败：编号重复或关联数据不存在");
        }
    }

    private void ensureUser(String username, String realName, String role, String phone, String email, Map<String, Object> body) {
        if (username == null || userMapper.findByUsername(username) != null) return;
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setRealName(realName);
        u.setRole(role);
        u.setPhone(phone);
        u.setEmail(email);
        u.setStatus("正常");
        u.setPassword(authService.encodePassword(str(body.get("password")).isEmpty() ? "123456" : str(body.get("password"))));
        userMapper.insert(u);
        if (body.get("id") == null) {
            if (role.equals("STUDENT")) {
                var target = studentMapper.findByStudentNo(username);
                if (target != null) { target.setUserId(u.getId()); studentMapper.update(target); }
            } else {
                var target = teacherMapper.findByTeacherNo(username);
                if (target != null) { target.setUserId(u.getId()); teacherMapper.update(target); }
            }
        }
    }

    @Transactional
    public int remove(String resource, Long id) {
        requireAdmin();
        try {
            int n = switch (resource) {
                case "department" -> departmentMapper.deleteById(id);
                case "major" -> majorMapper.deleteById(id);
                case "class" -> classInfoMapper.deleteById(id);
                case "teacher" -> teacherMapper.deleteById(id);
                case "student" -> studentMapper.deleteById(id);
                case "course" -> courseMapper.deleteById(id);
                case "semester" -> semesterMapper.deleteById(id);
                case "teaching-class" -> teachingClassMapper.deleteById(id);
                case "user" -> userMapper.deleteById(id);
                default -> throw new BusinessException("未知资源类型：" + resource);
            };
            authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "删除" + resource, resource, "ID=" + id);
            return n;
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("无法删除：该记录已被其他业务数据引用");
        }
    }

    @Transactional
    public Map<String, Object> enroll(Requests.EnrollmentCreateRequest req) {
        requireAdmin();
        if (req == null || req.teachingClassId() == null || req.studentId() == null) {
            throw new BusinessException("教学班与学生不能为空");
        }
        TeachingClass tc = teachingClassMapper.findById(req.teachingClassId());
        if (tc == null) throw new BusinessException("教学班不存在");
        if (enrollmentMapper.findActive(tc.getId(), req.studentId()) != null) {
            throw new BusinessException("该学生已选修此教学班");
        }
        long count = enrollmentMapper.countSearch(tc.getId(), null, null, "正常", null);
        if (tc.getCapacity() != null && count >= tc.getCapacity()) {
            throw new BusinessException("教学班人数已满");
        }
        Enrollment e = new Enrollment();
        e.setTeachingClassId(tc.getId());
        e.setStudentId(req.studentId());
        e.setSemesterId(tc.getSemesterId());
        e.setStatus("正常");
        enrollmentMapper.insert(e);
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "添加选课",
                "enrollment", "教学班#" + tc.getId() + " 学生#" + req.studentId());
        return Map.of("id", e.getId());
    }

    public Map<String, Object> enrollments(Long teachingClassId, Long studentId, Long semesterId,
                                           String status, String keyword, int page, int size) {
        if ("TEACHER".equals(AuthContext.requireRole())) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            if (tea == null) throw new BusinessException("未关联教师档案");
            if (teachingClassId != null) {
                TeachingClass tc = teachingClassMapper.findById(teachingClassId);
                if (tc == null || !Objects.equals(tc.getTeacherId(), tea.getId())) {
                    throw new BusinessException(403, "无权查看其他教师教学班的选课名单");
                }
            } else {
                // 未指定教学班时，默认返回该教师第一个教学班，保证数据隔离
                List<Map<String, Object>> mine = teachingClassMapper.search(semesterId, tea.getId(), null, null);
                if (mine.isEmpty()) return Map.of("list", List.of(), "total", 0L);
                teachingClassId = ((Number) mine.get(0).get("id")).longValue();
            }
        }
        int safeSize = Math.min(Math.max(size, 1), 500);
        int offset = Math.max(page - 1, 0) * safeSize;
        Map<String, Object> res = new HashMap<>();
        res.put("list", enrollmentMapper.search(teachingClassId, studentId, semesterId, status, keyword, offset, safeSize));
        res.put("total", enrollmentMapper.countSearch(teachingClassId, studentId, semesterId, status, keyword));
        return res;
    }

    @Transactional
    public int removeEnrollment(Long id) {
        requireAdmin();
        Enrollment e = enrollmentMapper.findById(id);
        if (e == null) throw new BusinessException("选课记录不存在");
        if (gradeMapper.findByClassAndStudent(e.getTeachingClassId(), e.getStudentId()) != null) {
            throw new BusinessException("该学生已有成绩记录，不可退选");
        }
        int n = enrollmentMapper.deleteById(id);
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "删除选课", "enrollment", "ID=" + id);
        return n;
    }

    public List<AuditLog> logs(int limit) {
        requireAdmin();
        return auditLogMapper.listRecent(Math.min(Math.max(limit, 1), 200));
    }

    @FunctionalInterface
    private interface Inserter<T> { int insert(T t); }
    @FunctionalInterface
    private interface Updater<T> { int update(T t); }

    private <T> T savePojo(Map<String, Object> body, Class<T> clazz, Inserter<T> insert, Updater<T> update) {
        T obj;
        try {
            obj = clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new BusinessException("实例化失败：" + e.getMessage());
        }
        fill(obj, body);
        Long id = obj instanceof SysUser ? null : getId(obj);
        if (id == null) {
            insert.insert(obj);
        } else {
            update.update(obj);
        }
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(),
                id == null ? "新增" : "修改", clazz.getSimpleName(), String.valueOf(getId(obj)));
        return obj;
    }

    private Long getId(Object obj) {
        try {
            Field f = obj.getClass().getDeclaredField("id");
            f.setAccessible(true);
            return (Long) f.get(obj);
        } catch (Exception e) { return null; }
    }

    private void fill(Object obj, Map<String, Object> body) {
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (!body.containsKey(f.getName())) continue;
            Object v = body.get(f.getName());
            if (v == null) continue;
            try {
                f.setAccessible(true);
                Class<?> t = f.getType();
                if (t == String.class) f.set(obj, String.valueOf(v));
                else if (t == Long.class || t == long.class) f.set(obj, Long.valueOf(String.valueOf(v)));
                else if (t == Integer.class || t == int.class) f.set(obj, Integer.valueOf(String.valueOf(v)));
                else if (t == Double.class || t == double.class) f.set(obj, Double.valueOf(String.valueOf(v)));
            } catch (Exception e) {
                throw new BusinessException("字段格式错误：" + f.getName() + " = " + v);
            }
        }
    }

    private String str(Object o) { return o == null ? null : o.toString().trim().isEmpty() ? null : o.toString().trim(); }
    private Long longVal(Object o) { return o == null || o.toString().isBlank() ? null : Long.valueOf(o.toString()); }
    private int parseInt(Object o, int def) {
        if (o == null || o.toString().isBlank()) return def;
        try { return Integer.parseInt(o.toString()); } catch (NumberFormatException e) { return def; }
    }
    private long toLong(Object v) { return v == null ? 0 : ((Number) v).longValue(); }
    private double toDouble(Object v) { return v == null ? 0 : ((Number) v).doubleValue(); }
}
