package com.example.servlet;

import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Exam;
import com.example.mapper.ExamMapper;
import com.example.util.AuditUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/examManage")
public class ExamManageServlet extends BaseServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        try (SqlSession s = openSession()) {
            String classId = req.getParameter("classId");
            List<Exam> list;
            if (classId != null) {
                int eid = Integer.parseInt(classId);
                list = s.getMapper(ExamMapper.class).selectByClassId(eid);
            } else {
                list = s.getMapper(ExamMapper.class).selectAll();
            }
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Exam e = list.get(i);
                sb.append("{\"id\":").append(e.getId()).append(",\"examName\":\"").append(esc(e.getExamName()))
                  .append("\",\"courseId\":").append(e.getCourseId()).append(",\"courseName\":\"").append(esc(e.getCourseName()))
                  .append("\",\"classId\":").append(e.getClassId()).append(",\"className\":\"").append(esc(e.getClassName()))
                  .append("\",\"examDate\":\"").append(e.getExamDate()).append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "查询考试失败", e);
            writeFail(resp, "查询失败");
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdminOrTeacher(session, resp)) return;
        String account = getAccount(session);
        try (SqlSession s = openSession()) {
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
            writeSuccess(resp, "考试创建成功");
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "创建考试失败", e);
            writeFail(resp, "创建失败");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdminOrTeacher(session, resp)) return;
        String account = getAccount(session);
        try (SqlSession s = openSession()) {
            int id = Integer.parseInt(req.getParameter("id"));
            s.getMapper(ExamMapper.class).deleteById(id);
            s.commit();
            AuditUtil.log(account, "删除考试", "考试ID=" + id, "删除考试", req.getRemoteAddr());
            writeSuccess(resp, "删除成功");
        } catch (RuntimeException e) {
            writeFail(resp, "删除失败");
        }
    }
}
