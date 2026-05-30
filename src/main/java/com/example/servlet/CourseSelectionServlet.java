package com.example.servlet;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.AuditLog;
import com.example.entity.ClassCourse;
import com.example.entity.Course;
import com.example.entity.CourseSelection;
import com.example.mapper.AuditLogMapper;
import com.example.mapper.ClassCourseMapper;
import com.example.mapper.CourseMapper;
import com.example.mapper.CourseSelectionMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/courseSelection")
public class CourseSelectionServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(CourseSelectionServlet.class.getName());

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String role = (String) session.getAttribute("role");
        String account = (String) session.getAttribute("account");
        String studentAccount = req.getParameter("studentAccount");
        if (!"admin".equalsIgnoreCase(role)) {
            studentAccount = account; // 非管理员只能看自己的选课
        }
        if (studentAccount == null || studentAccount.isEmpty()) {
            resp.getWriter().print("{\"success\":false,\"message\":\"缺少学生账号\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            List<CourseSelection> list = s.getMapper(CourseSelectionMapper.class).selectByStudent(studentAccount);
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                CourseSelection c = list.get(i);
                sb.append("{\"courseId\":").append(c.getCourseId())
                  .append(",\"courseName\":\"").append(esc(c.getCourseName()))
                  .append("\",\"teacherAccount\":\"").append(esc(c.getTeacherAccount()))
                  .append("\",\"teacherName\":\"").append(esc(c.getTeacherName()))
                  .append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "查询选课失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"查询选课失败\"}");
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
        String account = (String) session.getAttribute("account");
        String role = (String) session.getAttribute("role");
        if (!"student".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"仅学生可以选课\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            int parsedCourseId = Integer.parseInt(req.getParameter("courseId"));
            CourseSelectionMapper selectionMapper = s.getMapper(CourseSelectionMapper.class);
            CourseMapper courseMapper = s.getMapper(CourseMapper.class);

            // 1. 检查是否已经选过该课程
            if (selectionMapper.checkExists(account, parsedCourseId) > 0) {
                resp.getWriter().print("{\"success\":false,\"message\":\"你已经选过这门课程了\"}");
                return;
            }

            // 2. 容量校验
            Course course = courseMapper.selectById(parsedCourseId);
            if (course == null) {
                resp.getWriter().print("{\"success\":false,\"message\":\"课程不存在\"}");
                return;
            }
            Integer capObj = course.getCapacity();
            int capacity = capObj != null ? capObj : 50;
            int selectedCount = selectionMapper.countByCourseId(parsedCourseId);
            if (selectedCount >= capacity) {
                resp.getWriter().print("{\"success\":false,\"message\":\"该课程已满员（容量: " + capacity + "），无法选课\"}");
                return;
            }

            // 3. 时间冲突校验：检查该课程排课时间是否与学生已选课程冲突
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

            // 4. 执行选课
            selectionMapper.insertSelection(account, parsedCourseId);
            addAuditLog(s, account, "选课", "课程ID:" + parsedCourseId, "选修课程: " + esc(course.getCourseName()), getClientIp(req));
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"选课成功\"}");
        } catch (NumberFormatException e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"参数格式错误\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "选课失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"选课失败\"}");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String account = (String) session.getAttribute("account");
        String role = (String) session.getAttribute("role");
        if (!"student".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"仅学生可以取消选课\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            int delCourseId = Integer.parseInt(req.getParameter("courseId"));
            CourseMapper courseMapper = s.getMapper(CourseMapper.class);
            Course course = courseMapper.selectById(delCourseId);
            s.getMapper(CourseSelectionMapper.class).deleteSelection(account, delCourseId);
            addAuditLog(s, account, "取消选课", "课程ID:" + delCourseId,
                course != null ? "取消选修: " + esc(course.getCourseName()) : "", getClientIp(req));
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"已取消选课\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "取消选课失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"取消选课失败\"}");
        }
    }

    private void addAuditLog(SqlSession s, String operator, String action, String target, String detail, String ip) {
        try {
            AuditLog log = new AuditLog();
            log.setOperatorAccount(operator);
            log.setAction(action);
            log.setTarget(target);
            log.setDetail(detail);
            log.setIp(ip);
            s.getMapper(AuditLogMapper.class).insertLog(log);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "记录审计日志失败", e);
        }
    }

    private String getClientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = req.getRemoteAddr();
        return ip;
    }

    private String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}

