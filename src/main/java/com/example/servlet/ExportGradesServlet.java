package com.example.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.example.entity.Grade;
import com.example.mapper.GradeMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/exportGrades")
public class ExportGradesServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 验证登录
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.sendError(403, "请先登录");
            return;
        }
        // 验证角色：仅管理员和教师可导出
        String role = (String) session.getAttribute("role");
        if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
            resp.sendError(403, "权限不足");
            return;
        }

        int examId = Integer.parseInt(req.getParameter("examId"));
        try (SqlSession s = MyBatisUtil.openSession();
             Workbook wb = new XSSFWorkbook()) {
            List<Grade> list = s.getMapper(GradeMapper.class).selectRankedByExamId(examId);
            Sheet sheet = wb.createSheet("成绩单");
            // 表头
            Row hr = sheet.createRow(0);
            String[] headers = {"排名", "学号", "姓名", "科目", "成绩"};
            for (int i = 0; i < headers.length; i++) hr.createCell(i).setCellValue(headers[i]);
            // 数据
            for (int i = 0; i < list.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Grade g = list.get(i);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(g.getStuId() != null ? g.getStuId() : "");
                row.createCell(2).setCellValue(g.getStudentName() != null ? g.getStudentName() : "");
                row.createCell(3).setCellValue(g.getExamName() != null ? g.getExamName() : "");
                Double score = g.getScore();
                row.createCell(4).setCellValue(score != null ? score : 0);
            }
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            resp.setHeader("Content-Disposition", "attachment;filename=grades.xlsx");
            wb.write(resp.getOutputStream());
        } catch (RuntimeException e) {
            resp.sendError(500, "导出失败");
        }
    }
}
