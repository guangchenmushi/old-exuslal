package com.example.entity;

public class ClassCourse {
    private Integer id;
    private Integer classId;
    private Integer courseId;
    private String scheduleTime;
    
    private String className;
    private String courseName;
    private String teacherAccount;
    private String teacherName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public String getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(String scheduleTime) { this.scheduleTime = scheduleTime; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getTeacherAccount() { return teacherAccount; }
    public void setTeacherAccount(String teacherAccount) { this.teacherAccount = teacherAccount; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
}
