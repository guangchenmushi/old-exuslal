package com.example.servlet;

import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Exam;
import com.example.mapper.ExamMapper;
import com.example.util.AuditUtil;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/examManage")
public class ExamManageServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ExamManageServlet.class.getName());

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (SqlSession s = MyBatisUtil.openSession()) {
            String classId = req.getParameter("classId");
            List<Exam> list;
            if (classId != null) {
                int eid = Integer.parseInt(classId);
                list = s.getMapper(ExamMapper.class).selectByClassId(eid);
            } else {
                list = s.getMapper(ExamMapper.class).selectAll();
            }
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Exam e = list.get(i);
                sb.append("{\"id\":").append(e.getId()).append(",\"examName\":\"").append(esc(e.getExamName()))
                  .append("\",\"courseId\":").append(e.getCourseId()).append(",\"courseName\":\"").append(esc(e.getCourseName()))
                  .append("\",\"classId\":").append(e.getClassId()).append(",\"className\":\"").append(esc(e.getClassName()))
                  .append("\",\"examDate\":\"").append(e.getExamDate()).append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "查询考试失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"查询失败\"}");
        }
    }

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
        String account = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            Exam e = new Exam();
            e.setExamName(req.getParameter("examName"));
            int examCourseId = Integer.parseInt(req.getParameter("courseId"));
            e.setCourseId(examCourseId);
            int examClassId = Integer.parseInt(req.getParameter("classId"));
            e.setClassId(examClassId);
            String dateStr = req.getParameter("examDate");
            if (dateStr != null && !dateStr.isEmpty()) e.setExamDate(Date.valueOf(dateStr));
            s.getMapper(ExamMapper.class).insertExam(e);
            s.commit();
            AuditUtil.log(account, "创建考试", e.getExamName(), "创建考试", req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"考试创建成功\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "创建考试失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"创建失败\"}");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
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
        String account = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            int id = Integer.parseInt(req.getParameter("id"));
            s.getMapper(ExamMapper.class).deleteById(id);
            s.commit();
            AuditUtil.log(account, "删除考试", "考试ID=" + id, "删除考试", req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"删除成功\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
