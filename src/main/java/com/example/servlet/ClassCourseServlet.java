package com.example.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.ClassCourse;
import com.example.mapper.ClassCourseMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/classCourse")
public class ClassCourseServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String classId = req.getParameter("classId");
        String teacherAccount = req.getParameter("teacherAccount");
        try (SqlSession s = openSession()) {
            List<ClassCourse> list;
            if (classId != null && !classId.isEmpty()) {
                int cid = Integer.parseInt(classId);
                list = s.getMapper(ClassCourseMapper.class).selectByClassId(cid);
            } else if (teacherAccount != null && !teacherAccount.isEmpty()) {
                list = s.getMapper(ClassCourseMapper.class).selectByTeacher(teacherAccount);
            } else {
                list = s.getMapper(ClassCourseMapper.class).selectAll();
            }
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                ClassCourse cc = list.get(i);
                sb.append("{\"id\":").append(cc.getId())
                  .append(",\"classId\":").append(cc.getClassId())
                  .append(",\"courseId\":").append(cc.getCourseId())
                  .append(",\"scheduleTime\":\"").append(esc(cc.getScheduleTime()))
                  .append("\",\"className\":\"").append(esc(cc.getClassName()))
                  .append("\",\"courseName\":\"").append(esc(cc.getCourseName()))
                  .append("\",\"teacherAccount\":\"").append(esc(cc.getTeacherAccount()))
                  .append("\",\"teacherName\":\"").append(esc(cc.getTeacherName()))
                  .append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            writeFail(resp, "查询失败");
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            ClassCourse cc = new ClassCourse();
            int ccClassId = Integer.parseInt(req.getParameter("classId"));
            cc.setClassId(ccClassId);
            int ccCourseId = Integer.parseInt(req.getParameter("courseId"));
            cc.setCourseId(ccCourseId);
            cc.setScheduleTime(req.getParameter("scheduleTime"));
            s.getMapper(ClassCourseMapper.class).insert(cc);
            s.commit();
            writeSuccess(resp, "排课成功");
        } catch (Exception e) {
            writeFail(resp, "排课失败");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            int deleteId = Integer.parseInt(req.getParameter("id"));
            s.getMapper(ClassCourseMapper.class).delete(deleteId);
            s.commit();
            writeSuccess(resp, "已删除排课");
        } catch (Exception e) {
            writeFail(resp, "操作失败");
        }
    }
}
