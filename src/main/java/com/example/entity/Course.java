package com.example.entity;

import java.sql.Timestamp;

public class Course {
    private Integer id;
    private String courseName;
    private String teacherAccount;
    private String teacherName;
    private Integer capacity;
    private Integer selectedCount;
    private Timestamp createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getTeacherAccount() { return teacherAccount; }
    public void setTeacherAccount(String teacherAccount) { this.teacherAccount = teacherAccount; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getSelectedCount() { return selectedCount; }
    public void setSelectedCount(Integer selectedCount) { this.selectedCount = selectedCount; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
}
