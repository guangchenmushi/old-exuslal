package com.example.entity;
import java.sql.Timestamp;
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private String publisherAccount;
    private Timestamp publishTime;
    private String targetRole;
    private String publisherName;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getPublisherAccount() { return publisherAccount; }
    public void setPublisherAccount(String publisherAccount) { this.publisherAccount = publisherAccount; }
    public Timestamp getPublishTime() { return publishTime; }
    public void setPublishTime(Timestamp publishTime) { this.publishTime = publishTime; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
}
