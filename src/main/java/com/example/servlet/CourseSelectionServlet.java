package com.example.servlet;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.ClassCourse;
import com.example.entity.Course;
import com.example.entity.CourseSelection;
import com.example.mapper.ClassCourseMapper;
import com.example.mapper.CourseMapper;
import com.example.mapper.CourseSelectionMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/courseSelection")
public class CourseSelectionServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String role = getRole(session);
        String account = getAccount(session);
        Integer classId = (Integer) session.getAttribute("classId");
        String studentAccount = req.getParameter("studentAccount");
        if (!"admin".equalsIgnoreCase(role)) {
            studentAccount = account;
        }
        if (studentAccount == null || studentAccount.isEmpty()) {
            writeFail(resp, "缺少学生账号");
            return;
        }
        try (SqlSession s = openSession()) {
            List<CourseSelection> list;
            if ("student".equalsIgnoreCase(role) && classId != null) {
                list = s.getMapper(CourseSelectionMapper.class).selectByStudentAndClass(studentAccount, classId);
            } else {
                list = s.getMapper(CourseSelectionMapper.class).selectByStudent(studentAccount);
            }
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                CourseSelection c = list.get(i);
                sb.append("{\"courseId\":").append(c.getCourseId())
                        .append(",\"courseName\":\"").append(esc(c.getCourseName()))
                        .append("\",\"teacherAccount\":\"").append(esc(c.getTeacherAccount()))
                        .append("\",\"teacherName\":\"").append(esc(c.getTeacherName()))
                        .append("\",\"scheduleTime\":\"").append(esc(c.getScheduleTime()))
                        .append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "查询选课失败", e);
            writeFail(resp, "查询选课失败");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String account = getAccount(session);
        String role = getRole(session);
        if (!"student".equalsIgnoreCase(role)) {
            writeFail(resp, "仅学生可以选课");
            return;
        }
        try (SqlSession s = openSession()) {
            int parsedCourseId = Integer.parseInt(req.getParameter("courseId"));
            CourseSelectionMapper selectionMapper = s.getMapper(CourseSelectionMapper.class);
            CourseMapper courseMapper = s.getMapper(CourseMapper.class);

            if (selectionMapper.checkExists(account, parsedCourseId) > 0) {
                writeFail(resp, "你已经选过这门课程了");
                return;
            }

            Course course = courseMapper.selectById(parsedCourseId);
            if (course == null) {
                writeFail(resp, "课程不存在");
                return;
            }
            Integer capObj = course.getCapacity();
            int capacity = capObj != null ? capObj : 50;
            int selectedCount = selectionMapper.countByCourseId(parsedCourseId);
            if (selectedCount >= capacity) {
                resp.getWriter().print("{\"success\":false,\"message\":\"该课程已满员（容量: " + capacity + "），无法选课\"}");
                return;
            }

            ClassCourseMapper ccMapper = s.getMapper(ClassCourseMapper.class);
            List<ClassCourse> newCourseSchedules = ccMapper.selectByCourseId(parsedCourseId);
            if (newCourseSchedules != null && !newCourseSchedules.isEmpty()) {
                List<CourseSelection> existingSelections = selectionMapper.selectByStudent(account);
                Set<String> existingTimes = new HashSet<>();
                for (CourseSelection sel : existingSelections) {
                    List<ClassCourse> existingSchedules = ccMapper.selectByCourseId(sel.getCourseId());
                    if (existingSchedules != null) {
                        for (ClassCourse ec : existingSchedules) {
                            if (ec.getScheduleTime() != null && !ec.getScheduleTime().isEmpty()) {
                                existingTimes.add(ec.getClassId() + ":" + ec.getScheduleTime());
                            }
                        }
                    }
                }
                for (ClassCourse nc : newCourseSchedules) {
                    if (nc.getScheduleTime() != null && !nc.getScheduleTime().isEmpty()) {
                        String key = nc.getClassId() + ":" + nc.getScheduleTime();
                        if (existingTimes.contains(key)) {
                            resp.getWriter().print("{\"success\":false,\"message\":\"课程时间冲突：该课程安排在「" + nc.getScheduleTime() + "」，与你已选课程时间重叠\"}");
                            return;
                        }
                    }
                }
            }

            selectionMapper.insertSelection(account, parsedCourseId);
            s.commit();
            writeSuccess(resp, "选课成功");
        } catch (NumberFormatException e) {
            writeFail(resp, "参数格式错误");
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "选课失败", e);
            writeFail(resp, "选课失败");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String account = getAccount(session);
        String role = getRole(session);
        if (!"student".equalsIgnoreCase(role)) {
            writeFail(resp, "仅学生可以取消选课");
            return;
        }
        try (SqlSession s = openSession()) {
            int delCourseId = Integer.parseInt(req.getParameter("courseId"));
            s.getMapper(CourseSelectionMapper.class).deleteSelection(account, delCourseId);
            s.commit();
            writeSuccess(resp, "已取消选课");
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "取消选课失败", e);
            writeFail(resp, "取消选课失败");
        }
    }
}
