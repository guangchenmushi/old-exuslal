package com.example.entity;
import java.sql.Timestamp;
import java.time.LocalDateTime;
public class Homework {
    private Integer id;
    private String title;
    private String content;
    private Integer courseId;
    private Integer classId;
    private String teacherAccount;
    private LocalDateTime deadline;
    private Timestamp createTime;
    private String courseName;
    private String className;
    private String teacherName;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public String getTeacherAccount() { return teacherAccount; }
    public void setTeacherAccount(String teacherAccount) { this.teacherAccount = teacherAccount; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
}
