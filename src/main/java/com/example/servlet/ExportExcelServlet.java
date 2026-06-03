package com.example.servlet;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.example.entity.User;
import com.example.mapper.UserMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/exportExcel")
public class ExportExcelServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession httpSession = requireLogin(req, resp);
            if (httpSession == null) return;
            if (!requireAdmin(httpSession, resp)) return;

            try (SqlSession session = openSession();
                 Workbook workbook = new XSSFWorkbook()) {

                UserMapper mapper = session.getMapper(UserMapper.class);
                List<User> list = mapper.selectByKeyword("");

                Sheet sheet = workbook.createSheet("学生信息表");
                String[] headers = {"学号", "姓名", "账号", "性别", "爱好", "电话"};
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < headers.length; i++) {
                    headerRow.createCell(i).setCellValue(headers[i]);
                }

                for (int i = 0; i < list.size(); i++) {
                    Row row = sheet.createRow(i + 1);
                    User u = list.get(i);
                    row.createCell(0).setCellValue(u.getStuId());
                    row.createCell(1).setCellValue(u.getName());
                    row.createCell(2).setCellValue(u.getAccount());
                    row.createCell(3).setCellValue(u.getGender());
                    row.createCell(4).setCellValue(u.getHobby());
                    row.createCell(5).setCellValue(u.getPhone());
                }

                resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                resp.setHeader("Content-Disposition", "attachment;filename=students_export.xlsx");
                workbook.write(resp.getOutputStream());
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "导出失败", e);
            try { resp.sendError(500, "导出失败"); } catch (IOException ignored) {}
        }
    }
}