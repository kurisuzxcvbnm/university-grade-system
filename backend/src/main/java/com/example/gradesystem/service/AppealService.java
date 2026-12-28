package com.example.gradesystem.service;

import com.example.gradesystem.common.BusinessException;
import com.example.gradesystem.config.AuthContext;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.Grade;
import com.example.gradesystem.entity.GradeAppeal;
import com.example.gradesystem.mapper.GradeAppealMapper;
import com.example.gradesystem.mapper.GradeMapper;
import com.example.gradesystem.mapper.StudentMapper;
import com.example.gradesystem.mapper.TeacherMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AppealService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final GradeAppealMapper appealMapper;
    private final GradeMapper gradeMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final AuthService authService;

    public AppealService(GradeAppealMapper appealMapper, GradeMapper gradeMapper,
                         StudentMapper studentMapper, TeacherMapper teacherMapper, AuthService authService) {
        this.appealMapper = appealMapper;
        this.gradeMapper = gradeMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.authService = authService;
    }

    public List<Map<String, Object>> list(String status) {
        String role = AuthContext.requireRole();
        Long studentId = null, handlerId = null;
        if ("STUDENT".equals(role)) {
            var stu = studentMapper.findByUserId(AuthContext.requireUserId());
            studentId = stu == null ? -1L : stu.getId();
        } else if ("TEACHER".equals(role)) {
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            handlerId = tea == null ? -1L : tea.getId();
        }
        return appealMapper.search(status, studentId, handlerId);
    }

    public GradeAppeal create(Requests.AppealCreateRequest req) {
        if (!"STUDENT".equals(AuthContext.requireRole())) throw new BusinessException(403, "仅学生可提交成绩复核申请");
        if (req == null || req.gradeId() == null || req.reason() == null || req.reason().isBlank()) {
            throw new BusinessException("请选择成绩并填写复核理由");
        }
        var stu = studentMapper.findByUserId(AuthContext.requireUserId());
        if (stu == null) throw new BusinessException("未关联学生档案");
        Grade grade = gradeMapper.findById(req.gradeId());
        if (grade == null || !Objects.equals(grade.getStudentId(), stu.getId())) {
            throw new BusinessException(403, "只能对自己的成绩发起复核");
        }
        GradeAppeal a = new GradeAppeal();
        a.setGradeId(grade.getId());
        a.setStudentId(stu.getId());
        a.setReason(req.reason().trim());
        a.setStatus("待处理");
        a.setCreateTime(LocalDateTime.now().format(FMT));
        appealMapper.insert(a);
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "提交复核申请",
                "grade_appeal", "成绩#" + grade.getId() + " " + req.reason());
        return a;
    }

    public GradeAppeal handle(Long id, Requests.AppealHandleRequest req) {
        String role = AuthContext.requireRole();
        if (!"ADMIN".equals(role) && !"TEACHER".equals(role)) throw new BusinessException(403, "无权处理复核申请");
        if (req == null || (!"已通过".equals(req.status()) && !"已驳回".equals(req.status()))) {
            throw new BusinessException("处理结果必须为「已通过」或「已驳回」");
        }
        GradeAppeal a = appealMapper.findById(id);
        if (a == null) throw new BusinessException("复核申请不存在");
        if (!"待处理".equals(a.getStatus())) throw new BusinessException("该申请已处理");
        if ("TEACHER".equals(role)) {
            Grade g = gradeMapper.findById(a.getGradeId());
            var tea = teacherMapper.findByUserId(AuthContext.requireUserId());
            // 教师可处理本班申请，仅给出处理意见；最终状态由教务管理员确认
            if (tea == null || g == null) throw new BusinessException(403, "无权处理该申请");
        }
        a.setStatus(req.status());
        a.setHandlerId(AuthContext.requireUserId());
        a.setHandleRemark(req.handleRemark());
        a.setHandleTime(LocalDateTime.now().format(FMT));
        appealMapper.update(a);
        authService.log(AuthContext.requireUserId(), AuthContext.get().realName(), "处理复核申请",
                "grade_appeal", "申请#" + id + " " + req.status());
        return a;
    }
}
