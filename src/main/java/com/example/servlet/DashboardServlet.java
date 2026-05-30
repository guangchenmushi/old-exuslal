package com.example.servlet;
import java.io.IOException;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.GradeMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            // 统计信息
            int studentCount = s.selectOne("com.example.mapper.UserMapper.selectCountByRole", "student");
            int teacherCount = s.selectOne("com.example.mapper.UserMapper.selectCountByRole", "teacher");
            int classCount = s.selectOne("com.example.mapper.ClassMapper.selectCount");
            int courseCount = s.selectOne("com.example.mapper.CourseMapper.selectCount");
            
            // 平均分
            GradeMapper gm = s.getMapper(GradeMapper.class);
            com.example.entity.Grade stats = gm.selectExamStats(null, null);
            
            StringBuilder sb = new StringBuilder("{\"success\":true,");
            sb.append("\"studentCount\":").append(studentCount);
            sb.append(",\"teacherCount\":").append(teacherCount);
            sb.append(",\"classCount\":").append(classCount);
            sb.append(",\"courseCount\":").append(courseCount);
            if (stats != null) {
                Double avg = stats.getAvgScore();
                sb.append(",\"avgScore\":").append(avg != null ? avg : 0);
                Double pass = stats.getPassRate();
                sb.append(",\"passRate\":").append(pass != null ? pass : 0);
            } else {
                sb.append(",\"avgScore\":0,\"passRate\":0");
            }
            sb.append("}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"服务器内部错误\"}");
        }
    }
}
