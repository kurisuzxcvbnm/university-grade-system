package com.example.gradesystem.dto;

import java.util.List;

public class Requests {
    public record LoginRequest(String username, String password) {}
    public record ChangePasswordRequest(String oldPassword, String newPassword) {}
    public record GradeSaveRequest(Long teachingClassId, Long studentId,
                                   Double regularScore, Double midtermScore,
                                   Double finalScore, Double labScore, String remark) {}
    public record GradeBatchSaveRequest(List<GradeSaveRequest> items) {}
    public record GradeSubmitRequest(List<Long> ids) {}
    public record GradeReviewRequest(List<Long> ids, String action, String remark) {}
    public record AppealCreateRequest(Long gradeId, String reason) {}
    public record AppealHandleRequest(String status, String handleRemark) {}
    public record EnrollmentCreateRequest(Long teachingClassId, Long studentId) {}
}
