package com.example.gradesystem.entity;

import java.io.Serializable;

public class TeachingClass implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private Long courseId;
    private Long teacherId;
    private Long semesterId;
    private String classTime;
    private String location;
    private Integer capacity;
    private String weekRange;
    private String targetClassIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }
    public String getClassTime() { return classTime; }
    public void setClassTime(String classTime) { this.classTime = classTime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getWeekRange() { return weekRange; }
    public void setWeekRange(String weekRange) { this.weekRange = weekRange; }
    public String getTargetClassIds() { return targetClassIds; }
    public void setTargetClassIds(String targetClassIds) { this.targetClassIds = targetClassIds; }
}
