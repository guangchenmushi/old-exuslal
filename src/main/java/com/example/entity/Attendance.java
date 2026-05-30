package com.example.entity;
import java.sql.Date;
import java.sql.Timestamp;
public class Attendance {
    private Integer id;
    private String studentAccount;
    private Integer courseId;
    private Integer classId;
    private Date date;
    private String status;
    private Timestamp createTime;
    private String studentName;
    private String courseName;
    private String stuId;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getStudentAccount() { return studentAccount; }
    public void setStudentAccount(String studentAccount) { this.studentAccount = studentAccount; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
}
