package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/listStudents")
public class ListStudentsServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ListStudentsServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("account") == null) {
                out.print("{\"success\": false, \"message\": \"请先登录\"}");
                return;
            }
            String role = (String) session.getAttribute("role");
            if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                out.print("{\"success\": false, \"message\": \"权限不足\"}");
                return;
            }

            String stuId = req.getParameter("stuId");
            String classId = req.getParameter("classId");
            String keyword = req.getParameter("keyword");

            try (SqlSession sqlSession = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                List<User> users;
                if (keyword != null && !keyword.trim().isEmpty()) {
                    users = mapper.fuzzySearch(keyword.trim(), null, null);
                } else if (classId != null && !classId.trim().isEmpty()) {
                    int cid = Integer.parseInt(classId);
                    users = mapper.selectByClassId(cid);
                } else if (stuId != null && !stuId.trim().isEmpty()) {
                    users = mapper.selectByStuId(stuId.trim());
                } else {
                    users = mapper.selectByStuId(null);
                }

                // 预分配容量：每条约300字符，避免频繁扩容
                StringBuilder json = new StringBuilder(64 + users.size() * 300);
                json.append("{\"success\":true,\"data\":[");
                for (int i = 0; i < users.size(); i++) {
                    if (i > 0) json.append(',');
                    User u = users.get(i);
                    json.append("{\"stu_id\":\"").append(escape(u.getStuId()))
                        .append("\",\"name\":\"").append(escape(u.getName()))
                        .append("\",\"account\":\"").append(escape(u.getAccount()))
                        .append("\",\"gender\":\"").append(escape(u.getGender()))
                        .append("\",\"hobby\":\"").append(escape(u.getHobby()))
                        .append("\",\"phone\":\"").append(escape(u.getPhone()))
                        .append("\"}");
                }
                json.append("]}");
                String result = json.toString();
                resp.setContentLength(result.getBytes("UTF-8").length);
                out.print(result);
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "查询失败", e);
            try { out.print("{\"success\": false, \"message\": \"服务器错误，请稍后重试\"}"); } catch (Exception ignored) {}
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}