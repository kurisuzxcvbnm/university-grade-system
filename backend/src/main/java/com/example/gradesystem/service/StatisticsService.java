package com.example.gradesystem.service;

import com.example.gradesystem.common.BusinessException;
import com.example.gradesystem.config.AuthContext;
import com.example.gradesystem.mapper.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsService {
    private final GradeMapper gradeMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final ClassInfoMapper classInfoMapper;
    private final GradeAppealMapper appealMapper;

    public StatisticsService(GradeMapper gradeMapper, StudentMapper studentMapper, TeacherMapper teacherMapper,
                             CourseMapper courseMapper, TeachingClassMapper teachingClassMapper,
                             ClassInfoMapper classInfoMapper, GradeAppealMapper appealMapper) {
        this.gradeMapper = gradeMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.teachingClassMapper = teachingClassMapper;
        this.classInfoMapper = classInfoMapper;
        this.appealMapper = appealMapper;
    }

    public Map<String, Object> overview() {
        Map<String, Object> summary = gradeMapper.overallSummary();
        long total = toLong(summary.get("total"));
        long fail = toLong(summary.get("fail_count"));
        Map<String, Object> res = new HashMap<>();
        res.put("studentCount", studentMapper.countSearch(null, null, null, null, null));
        res.put("teacherCount", teacherMapper.listAll().size());
        res.put("courseCount", courseMapper.listAll().size());
        res.put("classCount", classInfoMapper.listAll().size());
        res.put("gradeCount", total);
        res.put("avgScore", summary.get("avg_score"));
        res.put("maxScore", summary.get("max_score"));
        res.put("minScore", summary.get("min_score"));
        res.put("passRate", total == 0 ? 0 : Math.round((total - fail) * 10000.0 / total) / 100.0);
        res.put("failCount", fail);
        res.put("statusCounts", gradeMapper.countByStatus());
        res.put("distribution", gradeMapper.scoreDistribution());
        res.put("bySemester", gradeMapper.statisticsBySemester());
        res.put("byClass", gradeMapper.statisticsByClass());
        res.put("byCourse", gradeMapper.statisticsByCourse());
        res.put("topStudents", gradeMapper.topStudents(10));
        res.put("pendingAppeals", appealMapper.countPending());
        return res;
    }

    public Map<String, Object> teacherAnalysis(Long teachingClassId) {
        if (teachingClassId == null) throw new BusinessException("请选择教学班");
        Map<String, Object> tc = teachingClassMapper.findDetailById(teachingClassId);
        if (tc == null) throw new BusinessException("教学班不存在");
        String role = AuthContext.requireRole();
        if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            if (tea == null || !Objects.equals(tc.get("teacher_id"), tea.getId())) {
                throw new BusinessException(403, "无权查看其他教师的教学班统计");
            }
        }
        List<Map<String, Object>> rows = gradeMapper.search(null, null, teachingClassId, null, null, null,
                null, null, null, null, null, null, null, 0, 1000);
        int count = rows.size();
        double sum = 0, max = 0, min = 100;
        int fail = 0;
        Map<String, Integer> dist = new LinkedHashMap<>();
        for (String b : List.of("90-100", "80-89", "70-79", "60-69", "0-59")) dist.put(b, 0);
        for (Map<String, Object> r : rows) {
            Double s = toDouble(r.get("total_score"));
            sum += s;
            max = Math.max(max, s);
            min = Math.min(min, s);
            if (s < 60) fail++;
            String bucket = s >= 90 ? "90-100" : s >= 80 ? "80-89" : s >= 70 ? "70-79" : s >= 60 ? "60-69" : "0-59";
            dist.put(bucket, dist.getOrDefault(bucket, 0) + 1);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("teachingClass", tc);
        res.put("count", count);
        res.put("avgScore", count == 0 ? 0 : Math.round(sum / count * 100) / 100.0);
        res.put("maxScore", count == 0 ? 0 : max);
        res.put("minScore", count == 0 ? 0 : min);
        res.put("passRate", count == 0 ? 0 : Math.round((count - fail) * 10000.0 / count) / 100.0);
        res.put("failCount", fail);
        res.put("distribution", dist);
        res.put("grades", rows);
        return res;
    }

    public Map<String, Object> studentTranscript(Long studentId) {
        String role = AuthContext.requireRole();
        if ("STUDENT".equals(role)) {
            var stu = studentMapper.findByUserId(AuthContext.requireUserId());
            if (stu == null) throw new BusinessException("未关联学生档案");
            studentId = stu.getId();
        }
        if (studentId == null) throw new BusinessException("学生ID不能为空");
        Map<String, Object> student = studentMapper.findDetailById(studentId);
        if (student == null) throw new BusinessException("学生不存在");
        List<Map<String, Object>> grades = gradeMapper.search(null, null, null, null, null, null,
                studentId, null, null, null, null, null, null, 0, 1000);
        List<Map<String, Object>> semesters = gradeMapper.studentSemesterSummary(studentId);
        double totalCreditPoints = 0, totalCredits = 0;
        for (Map<String, Object> g : grades) {
            if ("已复核".equals(g.get("status"))) {
                totalCreditPoints += toDouble(g.get("credit_point"));
                totalCredits += toDouble(g.get("credits"));
            }
        }
        Long classId = student.get("class_id") == null ? null : ((Number) student.get("class_id")).longValue();
        List<Map<String, Object>> ranking = classId == null ? List.of() : gradeMapper.classRanking(classId);
        int rank = -1;
        for (int i = 0; i < ranking.size(); i++) {
            if (Objects.equals(ranking.get(i).get("student_id"), studentId)) { rank = i + 1; break; }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("student", student);
        res.put("grades", grades);
        res.put("semesters", semesters);
        res.put("gpa", totalCredits == 0 ? 0 : Math.round(totalCreditPoints / totalCredits * 100) / 100.0);
        res.put("totalCredits", totalCredits);
        res.put("totalCreditPoints", Math.round(totalCreditPoints * 100) / 100.0);
        res.put("classRank", rank);
        res.put("classSize", ranking.size());
        res.put("ranking", ranking.size() > 20 ? ranking.subList(0, 20) : ranking);
        return res;
    }

    private long toLong(Object v) { return v == null ? 0 : ((Number) v).longValue(); }
    private double toDouble(Object v) { return v == null ? 0 : ((Number) v).doubleValue(); }
}
