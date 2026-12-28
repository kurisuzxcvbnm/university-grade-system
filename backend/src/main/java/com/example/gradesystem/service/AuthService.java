package com.example.gradesystem.service;

import com.example.gradesystem.common.BusinessException;
import com.example.gradesystem.config.AuthContext;
import com.example.gradesystem.config.JwtUtil;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.AuditLog;
import com.example.gradesystem.entity.SysUser;
import com.example.gradesystem.mapper.AuditLogMapper;
import com.example.gradesystem.mapper.StudentMapper;
import com.example.gradesystem.mapper.SysUserMapper;
import com.example.gradesystem.mapper.TeacherMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final AuditLogMapper auditLogMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(SysUserMapper userMapper, StudentMapper studentMapper,
                       TeacherMapper teacherMapper, AuditLogMapper auditLogMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.auditLogMapper = auditLogMapper;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(Requests.LoginRequest req) {
        if (req == null || req.username() == null || req.password() == null) {
            throw new BusinessException("用户名和密码不能为空");
        }
        SysUser user = userMapper.findByUsername(req.username().trim());
        if (user == null || !encoder.matches(req.password(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!"正常".equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被停用，请联系教务管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), user.getRealName());
        log(user.getId(), user.getRealName(), "登录", "sys_user", "用户登录成功");
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("expiresIn", jwtUtil.getExpirationMs());
        result.put("user", profile(user));
        return result;
    }

    public Map<String, Object> currentUser() {
        SysUser user = userMapper.findById(AuthContext.requireUserId());
        if (user == null) throw new BusinessException(401, "用户不存在，请重新登录");
        return profile(user);
    }

    public void changePassword(Requests.ChangePasswordRequest req) {
        if (req == null || req.oldPassword() == null || req.newPassword() == null || req.newPassword().length() < 6) {
            throw new BusinessException("新密码长度不能少于 6 位");
        }
        SysUser user = userMapper.findById(AuthContext.requireUserId());
        if (user == null || !encoder.matches(req.oldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        userMapper.updatePassword(user.getId(), encoder.encode(req.newPassword()));
        log(user.getId(), user.getRealName(), "修改密码", "sys_user", "用户修改登录密码");
    }

    public String encodePassword(String raw) {
        return encoder.encode(raw);
    }

    private Map<String, Object> profile(SysUser user) {
        Map<String, Object> p = new HashMap<>();
        p.put("id", user.getId());
        p.put("username", user.getUsername());
        p.put("realName", user.getRealName());
        p.put("role", user.getRole());
        p.put("phone", user.getPhone());
        p.put("email", user.getEmail());
        p.put("status", user.getStatus());
        if ("STUDENT".equals(user.getRole())) {
            var stu = studentMapper.findByUserId(user.getId());
            if (stu != null) {
                p.put("studentId", stu.getId());
                p.put("studentNo", stu.getStudentNo());
                p.put("classId", stu.getClassId());
                p.put("majorId", stu.getMajorId());
                p.put("departmentId", stu.getDepartmentId());
                var detail = studentMapper.findDetailById(stu.getId());
                if (detail != null) {
                    p.put("className", detail.get("class_name"));
                    p.put("majorName", detail.get("major_name"));
                    p.put("departmentName", detail.get("department_name"));
                }
            }
        } else if ("TEACHER".equals(user.getRole())) {
            var tea = teacherMapper.findByUserId(user.getId());
            if (tea != null) {
                p.put("teacherId", tea.getId());
                p.put("teacherNo", tea.getTeacherNo());
                p.put("title", tea.getTitle());
                p.put("departmentId", tea.getDepartmentId());
            }
        }
        return p;
    }

    public void log(Long operatorId, String operatorName, String action, String target, String detail) {
        AuditLog log = new AuditLog();
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setAction(action);
        log.setTarget(target);
        log.setDetail(detail);
        log.setCreateTime(LocalDateTime.now().format(FMT));
        auditLogMapper.insert(log);
    }
}
