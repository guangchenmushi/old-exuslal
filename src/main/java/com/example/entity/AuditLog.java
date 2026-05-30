package com.example.entity;

import java.sql.Timestamp;

public class AuditLog {
    private Long id;
    private String operatorAccount;
    private String action;
    private String target;
    private String detail;
    private String ip;
    private Timestamp createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOperatorAccount() { return operatorAccount; }
    public void setOperatorAccount(String operatorAccount) { this.operatorAccount = operatorAccount; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
}
