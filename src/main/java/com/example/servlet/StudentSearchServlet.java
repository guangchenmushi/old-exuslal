package com.example.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/studentSearch")
public class StudentSearchServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("role") : null;
        String keyword = req.getParameter("keyword");
        String gender = req.getParameter("gender");
        String classId = req.getParameter("classId");
        try (SqlSession s = MyBatisUtil.openSession()) {
            UserMapper um = s.getMapper(UserMapper.class);
            List<User> list;
            // 管理员可以看到所有人，教师只能看到学生
            if ("admin".equalsIgnoreCase(role)) {
                list = um.fuzzySearch(
                    keyword != null && !keyword.isEmpty() ? keyword : null,
                    gender != null && !gender.isEmpty() ? gender : null,
                    classId != null && !classId.isEmpty() ? Integer.valueOf(classId) : null
                );
            } else {
                list = um.searchStudents(
                    keyword != null && !keyword.isEmpty() ? keyword : null,
                    gender != null && !gender.isEmpty() ? gender : null,
                    classId != null && !classId.isEmpty() ? Integer.valueOf(classId) : null
                );
            }
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                User u = list.get(i);
                sb.append("{\"stuId\":\"").append(esc(u.getStuId()))
                  .append("\",\"name\":\"").append(esc(u.getName()))
                  .append("\",\"account\":\"").append(esc(u.getAccount()))
                  .append("\",\"gender\":\"").append(esc(u.getGender()))
                  .append("\",\"hobby\":\"").append(esc(u.getHobby()))
                  .append("\",\"phone\":\"").append(esc(u.getPhone()))
                  .append("\",\"role\":\"").append(esc(u.getRole()))
                  .append("\",\"className\":\"").append(esc(u.getClassName()))
                  .append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"服务器内部错误\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
