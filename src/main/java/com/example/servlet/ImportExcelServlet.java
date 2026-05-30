package com.example.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/importExcel")
@MultipartConfig
public class ImportExcelServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ImportExcelServlet.class.getName());
    private static final DataFormatter formatter = new DataFormatter();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");

        try {
            HttpSession httpSession = req.getSession(false);
            if (httpSession == null || httpSession.getAttribute("account") == null) {
                resp.getWriter().print("{\"success\":false, \"message\":\"请先登录\"}");
                return;
            }
            String role = (String) httpSession.getAttribute("role");
            if (!"admin".equalsIgnoreCase(role)) {
                resp.getWriter().print("{\"success\":false, \"message\":\"权限不足\"}");
                return;
            }

            Part part = req.getPart("file");

            try (SqlSession session = MyBatisUtil.openSession();
                 Workbook workbook = WorkbookFactory.create(part.getInputStream())) {

                Sheet sheet = workbook.getSheetAt(0);
                UserMapper mapper = session.getMapper(UserMapper.class);
                List<User> batch = new ArrayList<>(50);
                int count = 0;

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;

                    String stuId = getCellValue(row.getCell(0));
                    String account = getCellValue(row.getCell(2));
                    if (account == null || account.trim().isEmpty()) {
                        account = stuId; // fallback: 用学号作为账号
                    }

                    // 跳过已存在的账号
                    if (mapper.selectByAccount(account) != null) continue;

                    User u = new User();
                    u.setStuId(stuId);
                    u.setName(getCellValue(row.getCell(1)));
                    u.setAccount(account);
                    u.setGender(getCellValue(row.getCell(3)));
                    u.setHobby(getCellValue(row.getCell(4)));
                    u.setPhone(getCellValue(row.getCell(5)));
                    u.setPassword(PasswordUtil.hash("123456"));
                    u.setRole("student");

                    batch.add(u);
                    count++;

                    // 每50条批量提交一次，减少数据库往返 + 释放内存
                    if (batch.size() >= 50) {
                        mapper.batchInsertUsers(batch);
                        session.commit();
                        batch.clear();
                    }
                }
                // 提交剩余批次
                if (!batch.isEmpty()) {
                    mapper.batchInsertUsers(batch);
                    session.commit();
                    batch.clear();
                }
                resp.getWriter().print("{\"success\":true, \"message\":\"成功导入 " + count + " 条数据\"}");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "导入失败", e);
            resp.getWriter().print("{\"success\":false, \"message\":\"导入失败，请检查文件格式\"}");
        }
    }


    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return formatter.formatCellValue(cell);
    }
}