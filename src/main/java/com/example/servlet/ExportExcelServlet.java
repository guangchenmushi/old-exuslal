package com.example.servlet;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level; // 修正：对应你实际的包名 util 和类名 MyBatisUtil
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/exportExcel")
public class ExportExcelServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ExportExcelServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession httpSession = req.getSession(false);
            if (httpSession == null || httpSession.getAttribute("account") == null) {
                resp.sendError(403, "请先登录");
                return;
            }
            String role = (String) httpSession.getAttribute("role");
            if (!"admin".equalsIgnoreCase(role)) {
                resp.sendError(403, "权限不足");
                return;
            }

            try (SqlSession session = MyBatisUtil.openSession();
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
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "导出失败", e);
            try { resp.sendError(500, "导出失败"); } catch (IOException ignored) {}
        }
    }
}