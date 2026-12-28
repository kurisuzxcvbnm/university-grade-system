package com.example.gradesystem.service;

import com.example.gradesystem.common.BusinessException;
import com.example.gradesystem.config.AuthContext;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.Course;
import com.example.gradesystem.entity.Enrollment;
import com.example.gradesystem.entity.Grade;
import com.example.gradesystem.entity.TeachingClass;
import com.example.gradesystem.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class GradeService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final GradeMapper gradeMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final CourseMapper courseMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final AuthService authService;

    public GradeService(GradeMapper gradeMapper, TeachingClassMapper teachingClassMapper,
                        EnrollmentMapper enrollmentMapper, CourseMapper courseMapper,
                        StudentMapper studentMapper, TeacherMapper teacherMapper, AuthService authService) {
        this.gradeMapper = gradeMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.courseMapper = courseMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.authService = authService;
    }

    public Map<String, Object> search(Long semesterId, Long courseId, Long teachingClassId, Long classId,
                                      Long majorId, Long departmentId, Long studentId, Long teacherId,
                                      String status, String passStatus, Double minScore, Double maxScore,
                                      String keyword, int page, int size) {
        String role = AuthContext.requireRole();
        if ("STUDENT".equals(role)) {
            var stu = studentMapper.findByUserId(AuthContext.requireUserId());
            if (stu == null) throw new BusinessException("未关联学生档案");
            studentId = stu.getId();
        } else if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            if (tea == null) throw new BusinessException("未关联教师档案");
            teacherId = tea.getId();
        }
        int safeSize = Math.min(Math.max(size, 1), 500);
        int offset = Math.max(page - 1, 0) * safeSize;
        List<Map<String, Object>> rows = gradeMapper.search(semesterId, courseId, teachingClassId, classId,
                majorId, departmentId, studentId, teacherId, status, passStatus, minScore, maxScore,
                keyword, offset, safeSize);
        long total = gradeMapper.countSearch(semesterId, courseId, teachingClassId, classId,
                majorId, departmentId, studentId, teacherId, status, passStatus, minScore, maxScore, keyword);
        Map<String, Object> result = new HashMap<>();
        result.put("list", rows);
        result.put("total", total);
        result.put("page", page);
        result.put("size", safeSize);
        return result;
    }

    public List<Map<String, Object>> searchAll(Long semesterId, Long courseId, Long teachingClassId,
                                               Long classId, Long studentId, String status, String keyword) {
        String role = AuthContext.requireRole();
        Long teacherId = null;
        if ("STUDENT".equals(role)) {
            var stu = studentMapper.findByUserId(AuthContext.requireUserId());
            studentId = stu == null ? -1L : stu.getId();
        } else if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            teacherId = tea == null ? -1L : tea.getId();
        }
        return gradeMapper.search(semesterId, courseId, teachingClassId, classId, null, null,
                studentId, teacherId, status, null, null, null, keyword, 0, 10000);
    }

    @Transactional
    public Grade save(Requests.GradeSaveRequest req) {
        String role = AuthContext.requireRole();
        if (!"ADMIN".equals(role) && !"TEACHER".equals(role)) {
            throw new BusinessException(403, "无权录入成绩");
        }
        if (req == null || req.teachingClassId() == null || req.studentId() == null) {
            throw new BusinessException("教学班与学生不能为空");
        }
        TeachingClass tc = teachingClassMapper.findById(req.teachingClassId());
        if (tc == null) throw new BusinessException("教学班不存在");
        if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            if (tea == null || !Objects.equals(tc.getTeacherId(), tea.getId())) {
                throw new BusinessException(403, "只能录入本人任教教学班的成绩");
            }
        }
        Enrollment en = enrollmentMapper.findActive(tc.getId(), req.studentId());
        if (en == null) throw new BusinessException("该学生未选修此教学班，无法录入成绩");

        validateScore(req.regularScore(), "平时成绩");
        validateScore(req.midtermScore(), "期中成绩");
        validateScore(req.finalScore(), "期末成绩");
        validateScore(req.labScore(), "实验成绩");
        if (req.finalScore() == null) throw new BusinessException("期末成绩不能为空");

        Grade grade = gradeMapper.findByClassAndStudent(tc.getId(), req.studentId());
        boolean isNew = grade == null;
        if (isNew) {
            grade = new Grade();
            grade.setEnrollmentId(en.getId());
            grade.setTeachingClassId(tc.getId());
            grade.setStudentId(req.studentId());
            Course course = courseMapper.findById(tc.getCourseId());
            grade.setCourseId(tc.getCourseId());
            grade.setSemesterId(tc.getSemesterId());
            applyScores(grade, req, course == null ? 0.0 : course.getCredits());
        } else {
            if ("TEACHER".equals(role) && "已复核".equals(grade.getStatus())) {
                throw new BusinessException("成绩已复核归档，教师不可直接修改，请提交复核申请");
            }
            Course course = courseMapper.findById(tc.getCourseId());
            applyScores(grade, req, course == null ? 0.0 : course.getCredits());
            grade.setStatus("草稿");
            grade.setReviewedBy(null);
            grade.setReviewedAt(null);
        }
        grade.setRecordedBy(AuthContext.requireUserId());
        grade.setRecordedAt(LocalDateTime.now().format(FMT));
        if (isNew) {
            gradeMapper.insert(grade);
            authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "录入成绩",
                    "grade", "教学班#" + tc.getId() + " 学生#" + req.studentId() + " 总评 " + grade.getTotalScore());
        } else {
            gradeMapper.update(grade);
            authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "修改成绩",
                    "grade", "成绩#" + grade.getId() + " 总评 " + grade.getTotalScore());
        }
        return grade;
    }

    @Transactional
    public int batchSave(Requests.GradeBatchSaveRequest req) {
        if (req == null || req.items() == null || req.items().isEmpty()) {
            throw new BusinessException("批量保存数据不能为空");
        }
        int count = 0;
        for (Requests.GradeSaveRequest item : req.items()) {
            save(item);
            count++;
        }
        return count;
    }

    @Transactional
    public int submit(Requests.GradeSubmitRequest req) {
        String role = AuthContext.requireRole();
        if (!"ADMIN".equals(role) && !"TEACHER".equals(role)) throw new BusinessException(403, "无权提交成绩");
        if (req == null || req.ids() == null || req.ids().isEmpty()) throw new BusinessException("请选择要提交的成绩");
        int count = 0;
        String now = LocalDateTime.now().format(FMT);
        for (Long id : req.ids()) {
            Grade g = gradeMapper.findById(id);
            if (g == null) continue;
            if (!"ADMIN".equals(role)) {
                TeachingClass tc = teachingClassMapper.findById(g.getTeachingClassId());
                var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
                if (tea == null || tc == null || !Objects.equals(tc.getTeacherId(), tea.getId())) {
                    throw new BusinessException(403, "只能提交本人任教教学班的成绩");
                }
            }
            if ("已复核".equals(g.getStatus())) continue;
            g.setStatus("已提交");
            g.setSubmittedAt(now);
            gradeMapper.update(g);
            count++;
        }
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "提交成绩审核",
                "grade", "提交 " + count + " 条成绩");
        return count;
    }

    @Transactional
    public int review(Requests.GradeReviewRequest req) {
        if (!"ADMIN".equals(AuthContext.requireRole())) throw new BusinessException(403, "仅教务管理员可复核成绩");
        if (req == null || req.ids() == null || req.ids().isEmpty()) throw new BusinessException("请选择要复核的成绩");
        String target = "驳回".equals(req.action()) ? "草稿" : "已复核";
        int count = 0;
        String now = LocalDateTime.now().format(FMT);
        for (Long id : req.ids()) {
            Grade g = gradeMapper.findById(id);
            if (g == null) continue;
            g.setStatus(target);
            g.setReviewedBy(AuthContext.requireUserId());
            g.setReviewedAt(now);
            if (req.remark() != null && !req.remark().isBlank()) g.setRemark(req.remark());
            gradeMapper.update(g);
            count++;
        }
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "复核成绩",
                "grade", req.action() + " " + count + " 条成绩");
        return count;
    }

    public byte[] exportCsv(Long semesterId, Long courseId, Long teachingClassId, Long classId,
                            Long studentId, String status, String keyword) {
        List<Map<String, Object>> rows = searchAll(semesterId, courseId, teachingClassId, classId, studentId, status, keyword);
        StringBuilder sb = new StringBuilder();
        sb.append("学号,姓名,班级,专业,课程代码,课程名称,学分,教学班,任课教师,学期,平时,期中,期末,实验,总评,绩点,等级,状态\n");
        for (Map<String, Object> r : rows) {
            sb.append(cell(r.get("student_no"))).append(',')
              .append(cell(r.get("student_name"))).append(',')
              .append(cell(r.get("class_name"))).append(',')
              .append(cell(r.get("major_name"))).append(',')
              .append(cell(r.get("course_code"))).append(',')
              .append(cell(r.get("course_name"))).append(',')
              .append(cell(r.get("credits"))).append(',')
              .append(cell(r.get("teaching_class_code"))).append(',')
              .append(cell(r.get("teacher_name"))).append(',')
              .append(cell(r.get("semester_name"))).append(',')
              .append(cell(r.get("regular_score"))).append(',')
              .append(cell(r.get("midterm_score"))).append(',')
              .append(cell(r.get("final_score"))).append(',')
              .append(cell(r.get("lab_score"))).append(',')
              .append(cell(r.get("total_score"))).append(',')
              .append(cell(r.get("grade_point"))).append(',')
              .append(cell(r.get("letter_grade"))).append(',')
              .append(cell(r.get("status"))).append('\n');
        }
        // UTF-8 BOM for Excel
        byte[] content = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] out = new byte[bom.length + content.length];
        System.arraycopy(bom, 0, out, 0, bom.length);
        System.arraycopy(content, 0, out, bom.length, content.length);
        return out;
    }

    private String cell(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private void validateScore(Double score, String label) {
        if (score != null && (score < 0 || score > 100)) {
            throw new BusinessException(label + "必须在 0~100 之间");
        }
    }

    private void applyScores(Grade grade, Requests.GradeSaveRequest req, double credits) {
        double regular = req.regularScore() == null ? 0 : req.regularScore();
        double midterm = req.midtermScore() == null ? 0 : req.midtermScore();
        double finalScore = req.finalScore();
        double total;
        if (req.labScore() != null) {
            total = regular * 0.3 + midterm * 0.2 + finalScore * 0.4 + req.labScore() * 0.1;
        } else {
            total = regular * 0.3 + midterm * 0.2 + finalScore * 0.5;
        }
        total = Math.round(total * 10) / 10.0;
        double point;
        String letter;
        if (total >= 90) { point = 4.0; letter = "优秀(A)"; }
        else if (total >= 85) { point = 3.7; letter = "良好(B+)"; }
        else if (total >= 80) { point = 3.0; letter = "良好(B)"; }
        else if (total >= 75) { point = 2.7; letter = "中等(C+)"; }
        else if (total >= 70) { point = 2.0; letter = "中等(C)"; }
        else if (total >= 65) { point = 1.7; letter = "及格(D+)"; }
        else if (total >= 60) { point = 1.0; letter = "及格(D)"; }
        else { point = 0.0; letter = "不及格(F)"; }
        grade.setRegularScore(regular);
        grade.setMidtermScore(midterm);
        grade.setFinalScore(finalScore);
        grade.setLabScore(req.labScore());
        grade.setTotalScore(total);
        grade.setGradePoint(point);
        grade.setCreditPoint(Math.round(point * credits * 100) / 100.0);
        grade.setLetterGrade(letter);
        grade.setPassStatus(total >= 60 ? "通过" : "不通过");
        grade.setRemark(req.remark());
    }
}
