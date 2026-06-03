package com.example.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Course;
import com.example.mapper.CourseMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/courseManage")
public class CourseManageServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            List<Course> list = s.getMapper(CourseMapper.class).selectAllWithCount();
            StringBuilder sb = new StringBuilder(beginJsonArray());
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
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            writeFail(resp, "操作失败");
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdminOrTeacher(session, resp)) return;
        try (SqlSession s = openSession()) {
            Course c = new Course();
            c.setCourseName(req.getParameter("courseName"));
            c.setTeacherAccount(req.getParameter("teacherAccount"));
            s.getMapper(CourseMapper.class).insertCourse(c);
            s.commit();
            writeSuccess(resp, "课程创建成功");
        } catch (Exception e) {
            writeFail(resp, "操作失败");
        }
    }
}
