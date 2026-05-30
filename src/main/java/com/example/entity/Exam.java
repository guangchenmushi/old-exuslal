package com.example.entity;

import java.sql.Date;
import java.sql.Timestamp;

public class Exam {
    private Integer id;
    private String examName;
    private Integer courseId;
    private Integer classId;
    private Date examDate;
    private Timestamp createTime;

    // 展示用关联字段
    private String courseName;
    private String className;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Date getExamDate() { return examDate; }
    public void setExamDate(Date examDate) { this.examDate = examDate; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
