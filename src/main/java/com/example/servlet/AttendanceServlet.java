package com.example.servlet;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Attendance;
import com.example.mapper.AttendanceMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/attendance")
public class AttendanceServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("role") : null;
        if (session == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            AttendanceMapper mapper = s.getMapper(AttendanceMapper.class);
            List<Attendance> list;
            if ("student".equalsIgnoreCase(role)) {
                String acct = (String) session.getAttribute("account");
                list = acct != null ? mapper.selectByStudent(acct) : java.util.Collections.emptyList();
            } else {
                String courseId = req.getParameter("courseId");
                String classId = req.getParameter("classId");
                String date = req.getParameter("date");
                if (courseId != null && classId != null) {
                    int cid = Integer.parseInt(courseId);
                    int clid = Integer.parseInt(classId);
                    list = mapper.selectByClass(cid, clid, date);
                } else if (courseId != null) {
                    int cid = Integer.parseInt(courseId);
                    list = mapper.selectByCourseAndDate(cid, date);
                } else {
                    resp.getWriter().print("{\"success\":false,\"message\":\"缺少参数\"}"); return;
                }
            }
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Attendance a = list.get(i);
                sb.append("{\"id\":").append(a.getId())
                  .append(",\"studentAccount\":\"").append(esc(a.getStudentAccount()))
                  .append("\",\"studentName\":\"").append(esc(a.getStudentName()))
                  .append("\",\"stuId\":\"").append(esc(a.getStuId()))
                  .append("\",\"courseName\":\"").append(esc(a.getCourseName()))
                  .append("\",\"date\":\"").append(a.getDate())
                  .append("\",\"status\":\"").append(esc(a.getStatus())).append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询失败\"}");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8"); resp.setContentType("application/json;charset=UTF-8");
        try (SqlSession s = MyBatisUtil.openSession()) {
            AttendanceMapper mapper = s.getMapper(AttendanceMapper.class);
            String[] accounts = req.getParameterValues("accounts[]");
            String[] statuses = req.getParameterValues("statuses[]");
            int courseId = Integer.parseInt(req.getParameter("courseId"));
            int classId = Integer.parseInt(req.getParameter("classId"));
            String date = req.getParameter("date");
            if (accounts != null) {
                for (int i = 0; i < accounts.length; i++) {
                    Attendance a = new Attendance();
                    a.setStudentAccount(accounts[i]);
                    a.setCourseId(courseId);
                    a.setClassId(classId);
                    a.setDate(Date.valueOf(date));
                    a.setStatus(statuses != null && i < statuses.length ? statuses[i] : "normal");
                    mapper.upsert(a);
                }
            }
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"考勤已保存\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"保存考勤失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
