package com.example.entity;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 学生信息 Excel 导出/导入模型
 */
public class StudentExcelRow {

    @ExcelProperty("学号")
    private String stuId;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("性别")
    private String gender;

    @ExcelProperty("爱好")
    private String hobby;

    @ExcelProperty("电话")
    private String phone;

    public StudentExcelRow() {}

    public StudentExcelRow(User u) {
        this.stuId = u.getStuId();
        this.name = u.getName();
        this.account = u.getAccount();
        this.gender = u.getGender();
        this.hobby = u.getHobby();
        this.phone = u.getPhone();
    }

    // Getters & Setters
    public String getStuId() { return stuId; }
    public void setStuId(String stuId) { this.stuId = stuId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getHobby() { return hobby; }
    public void setHobby(String hobby) { this.hobby = hobby; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
