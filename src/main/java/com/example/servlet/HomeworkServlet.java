package com.example.servlet;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Homework;
import com.example.entity.HomeworkSubmission;
import com.example.entity.User;
import com.example.mapper.HomeworkMapper;
import com.example.mapper.HomeworkSubmissionMapper;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/homework")
public class HomeworkServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("role") : null;
        if (session == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        // 查看作业提交状态
        String view = req.getParameter("view");
        if ("submissions".equalsIgnoreCase(view)) {
            handleSubmissions(req, resp);
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            HomeworkMapper mapper = s.getMapper(HomeworkMapper.class);
            List<Homework> list;
            if ("admin".equalsIgnoreCase(role)) {
                list = mapper.selectAll();
            } else if ("teacher".equalsIgnoreCase(role)) {
                String acct = (String) session.getAttribute("account");
                list = acct != null ? mapper.selectByTeacher(acct) : java.util.Collections.emptyList();
            } else if ("student".equalsIgnoreCase(role)) {
                Object classIdObj = session.getAttribute("classId");
                Integer classId = (classIdObj instanceof Integer) ? (Integer) classIdObj : null;
                list = classId != null ? mapper.selectByStudent(classId) : java.util.Collections.emptyList();
            } else {
                String classIdStr = req.getParameter("classId");
                int parsedClassId = classIdStr != null ? Integer.parseInt(classIdStr) : 0;
                list = (classIdStr != null) ? mapper.selectByClass(parsedClassId) : java.util.Collections.emptyList();
            }
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Homework h = list.get(i);
                Integer courseId = h.getCourseId();
                Integer classId = h.getClassId();
                sb.append("{\"id\":").append(h.getId())
                  .append(",\"title\":\"").append(esc(h.getTitle()))
                  .append("\",\"content\":\"").append(esc(h.getContent()))
                  .append("\",\"courseName\":\"").append(esc(h.getCourseName()))
                  .append("\",\"className\":\"").append(esc(h.getClassName()))
                  .append("\",\"teacherName\":\"").append(esc(h.getTeacherName()))
                  .append("\",\"deadline\":\"").append(h.getDeadline())
                  .append("\",\"courseId\":").append(courseId != null ? courseId : 0)
                  .append(",\"classId\":").append(classId != null ? classId : 0).append("}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        }
    }

    // 处理作业提交状态查询
    private void handleSubmissions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String homeworkIdStr = req.getParameter("homeworkId");
        String classIdStr = req.getParameter("classId");
        if (homeworkIdStr == null || classIdStr == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"缺少参数\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            int homeworkId = Integer.parseInt(homeworkIdStr);
            int classId = Integer.parseInt(classIdStr);
            // 获取班级所有学生
            List<User> students = s.getMapper(UserMapper.class).selectByClassId(classId);
            // 获取已提交的学生账号
            List<HomeworkSubmission> subs = s.getMapper(HomeworkSubmissionMapper.class).selectByHomework(homeworkId);
            java.util.Set<String> submittedAccounts = new java.util.HashSet<>();
            for (HomeworkSubmission sub : subs) {
                submittedAccounts.add(sub.getStudentAccount());
            }
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            boolean first = true;
            for (User student : students) {
                if (!first) sb.append(',');
                first = false;
                boolean submitted = submittedAccounts.contains(student.getAccount());
                sb.append("{\"stuId\":\"").append(esc(student.getStuId()))
                  .append("\",\"name\":\"").append(esc(student.getName()))
                  .append("\",\"account\":\"").append(esc(student.getAccount()))
                  .append("\",\"submitted\":").append(submitted)
                  .append("}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询失败\"}");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8"); resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null) { resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}"); return; }
        String role = (String) session.getAttribute("role");
        try (SqlSession s = MyBatisUtil.openSession()) {
            if ("student".equalsIgnoreCase(role)) {
                HomeworkSubmission hs = new HomeworkSubmission();
                int hwId = Integer.parseInt(req.getParameter("homeworkId"));
                hs.setHomeworkId(hwId);
                hs.setStudentAccount((String) session.getAttribute("account"));
                hs.setSubmitContent(req.getParameter("content"));
                s.getMapper(HomeworkSubmissionMapper.class).insert(hs);
                resp.getWriter().print("{\"success\":true,\"message\":\"提交成功\"}");
            } else {
                Homework h = new Homework();
                h.setTitle(req.getParameter("title"));
                h.setContent(req.getParameter("content"));
                int cId = Integer.parseInt(req.getParameter("courseId"));
                int clId = Integer.parseInt(req.getParameter("classId"));
                h.setCourseId(cId);
                h.setClassId(clId);
                h.setTeacherAccount((String) session.getAttribute("account"));
                String dl = req.getParameter("deadline");
                if (dl != null && !dl.isEmpty()) {
                    h.setDeadline(LocalDateTime.parse(dl, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
                }
                s.getMapper(HomeworkMapper.class).insert(h);
                resp.getWriter().print("{\"success\":true,\"message\":\"作业创建成功\"}");
            }
            s.commit();
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
