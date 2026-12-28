package com.example.gradesystem.entity;

import java.io.Serializable;

public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long teachingClassId;
    private Long studentId;
    private Long semesterId;
    private String enrollTime;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTeachingClassId() { return teachingClassId; }
    public void setTeachingClassId(Long teachingClassId) { this.teachingClassId = teachingClassId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public String getEnrollTime() { return enrollTime; }
    public void setEnrollTime(String enrollTime) { this.enrollTime = enrollTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
