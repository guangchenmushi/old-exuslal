package com.example.entity;
import java.sql.Timestamp;
public class HomeworkSubmission {
    private Integer id;
    private Integer homeworkId;
    private String studentAccount;
    private String submitContent;
    private String filePath;
    private Double score;
    private Timestamp submitTime;
    private String studentName;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getHomeworkId() { return homeworkId; }
    public void setHomeworkId(Integer homeworkId) { this.homeworkId = homeworkId; }
    public String getStudentAccount() { return studentAccount; }
    public void setStudentAccount(String studentAccount) { this.studentAccount = studentAccount; }
    public String getSubmitContent() { return submitContent; }
    public void setSubmitContent(String submitContent) { this.submitContent = submitContent; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public Timestamp getSubmitTime() { return submitTime; }
    public void setSubmitTime(Timestamp submitTime) { this.submitTime = submitTime; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
