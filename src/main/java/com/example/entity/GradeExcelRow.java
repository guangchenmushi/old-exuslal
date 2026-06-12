package com.example.entity;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 成绩 Excel 导入/导出模型
 */
public class GradeExcelRow {

    @ExcelProperty("学号/账号")
    private String account;

    @ExcelProperty("成绩")
    private Double score;

    public GradeExcelRow() {}

    public GradeExcelRow(String account, Double score) {
        this.account = account;
        this.score = score;
    }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}
