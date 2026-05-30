package com.example.entity;

import java.sql.Timestamp;

public class Grade {
    private Integer id;
    private Integer examId;
    private String studentAccount;
    private Double score;
    private Timestamp createTime;

    // 展示用关联字段
    private String studentName;
    private String stuId;
    private String examName;
    private String className;

    // 统计用字段
    private Double avgScore;
    private Double passRate;
    private Integer total;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getExamId() { return examId; }
    public void setExamId(Integer examId) { this.examId = examId; }
    public String getStudentAccount() { return studentAccount; }
    public void setStudentAccount(String studentAccount) { this.studentAccount = studentAccount; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public Double getAvgScore() { return avgScore; }
    public void setAvgScore(Double avgScore) { this.avgScore = avgScore; }
    public Double getPassRate() { return passRate; }
    public void setPassRate(Double passRate) { this.passRate = passRate; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
}
