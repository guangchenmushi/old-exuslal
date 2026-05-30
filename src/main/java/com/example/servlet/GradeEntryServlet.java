package com.example.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import com.example.entity.Grade;
import com.example.mapper.GradeMapper;
import com.example.util.AuditUtil;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/gradeEntry")
@MultipartConfig
public class GradeEntryServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(GradeEntryServlet.class.getName());

    /** 单个录入 */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String role = (String) session.getAttribute("role");
        if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
            return;
        }
        String operator = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            Grade g = new Grade();
            int entryExamId = Integer.parseInt(req.getParameter("examId"));
            g.setExamId(entryExamId);
            g.setStudentAccount(req.getParameter("studentAccount"));
            double entryScore = Double.parseDouble(req.getParameter("score"));
            g.setScore(entryScore);
            s.getMapper(GradeMapper.class).insertGrade(g);
            s.commit();
            AuditUtil.log(operator, "录入成绩", "考试" + g.getExamId() + "/学生" + g.getStudentAccount(), "录入成绩:" + g.getScore(), req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"成绩录入成功\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "录入成绩失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"录入成绩失败\"}");
        }
    }

    /** Excel 批量导入成绩 */
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String role = (String) session.getAttribute("role");
        if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
            return;
        }
        String operator = (String) session.getAttribute("account");
        try {
            int batchExamId = Integer.parseInt(req.getParameter("examId"));
            Part part = req.getPart("file");
            if (part == null || part.getSize() == 0) {
                resp.getWriter().print("{\"success\":false,\"message\":\"请上传文件\"}");
                return;
            }
            try (SqlSession s = MyBatisUtil.openSession();
                 Workbook wb = WorkbookFactory.create(part.getInputStream())) {
                Sheet sheet = wb.getSheetAt(0);
                GradeMapper mapper = s.getMapper(GradeMapper.class);
                List<Grade> batch = new ArrayList<>(50);
                DataFormatter df = new DataFormatter();
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;
                    String account = df.formatCellValue(row.getCell(0)).trim();
                    String scoreStr = df.formatCellValue(row.getCell(1)).trim();
                    if (account.isEmpty() || scoreStr.isEmpty()) continue;
                    Grade g = new Grade();
                    g.setExamId(batchExamId);
                    g.setStudentAccount(account);
                    double batchScore = Double.parseDouble(scoreStr);
                    g.setScore(batchScore);
                    batch.add(g);
                    if (batch.size() >= 50) {
                        mapper.batchInsertGrades(batch);
                        s.commit();
                        batch.clear();
                    }
                }
                if (!batch.isEmpty()) {
                    mapper.batchInsertGrades(batch);
                    s.commit();
                }
                AuditUtil.log(operator, "批量导入成绩", "考试ID=" + batchExamId, "批量导入成绩", req.getRemoteAddr());
                resp.getWriter().print("{\"success\":true,\"message\":\"成绩导入成功\"}");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "导入成绩失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"导入成绩失败\"}");
        }
    }
}
