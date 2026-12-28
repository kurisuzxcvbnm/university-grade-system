package com.example.gradesystem.entity;

import java.io.Serializable;

public class GradeAppeal implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long gradeId;
    private Long studentId;
    private String reason;
    private String status;
    private Long handlerId;
    private String handleRemark;
    private String createTime;
    private String handleTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGradeId() { return gradeId; }
    public void setGradeId(Long gradeId) { this.gradeId = gradeId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }
    public String getHandleRemark() { return handleRemark; }
    public void setHandleRemark(String handleRemark) { this.handleRemark = handleRemark; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getHandleTime() { return handleTime; }
    public void setHandleTime(String handleTime) { this.handleTime = handleTime; }
}
