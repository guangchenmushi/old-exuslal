package com.example.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Course;
import com.example.mapper.CourseMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/courseManage")
public class CourseManageServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            List<Course> list = s.getMapper(CourseMapper.class).selectAllWithCount();
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Course c = list.get(i);
                Integer capObj = c.getCapacity();
                int cap = capObj != null ? capObj : 50;
                Integer selObj = c.getSelectedCount();
                int sel = selObj != null ? selObj : 0;
                sb.append("{\"id\":").append(c.getId())
                  .append(",\"courseName\":\"").append(esc(c.getCourseName()))
                  .append("\",\"teacherAccount\":\"").append(esc(c.getTeacherAccount()))
                  .append("\",\"teacherName\":\"").append(esc(c.getTeacherName()))
                  .append("\",\"capacity\":").append(cap)
                  .append(",\"selectedCount\":").append(sel)
                  .append("}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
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
        try (SqlSession s = MyBatisUtil.openSession()) {
            Course c = new Course();
            c.setCourseName(req.getParameter("courseName"));
            c.setTeacherAccount(req.getParameter("teacherAccount"));
            s.getMapper(CourseMapper.class).insertCourse(c);
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"课程创建成功\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
        }
    }

    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
