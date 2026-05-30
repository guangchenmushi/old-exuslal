package com.example.servlet;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;
import com.example.util.PasswordUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/updateStudent")
public class UpdateStudentServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(UpdateStudentServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        try {
            String account = req.getParameter("account");
            String password = req.getParameter("password");
            String gender = req.getParameter("gender");
            String hobby = req.getParameter("hobby");
            String phone = req.getParameter("phone");
            String securityQuestion = req.getParameter("securityQuestion");
            String securityAnswer = req.getParameter("securityAnswer");

            if (account == null || account.trim().isEmpty()) {
                resp.getWriter().write("{\"success\":false,\"message\":\"Account is required\"}");
                return;
            }

            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("account") == null) {
                resp.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
                return;
            }
            String role = (String) session.getAttribute("role");
            if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                resp.getWriter().write("{\"success\":false,\"message\":\"权限不足\"}");
                return;
            }

            try (SqlSession sessionDb = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
                UserMapper mapper = sessionDb.getMapper(UserMapper.class);
                User user = new User();
                user.setAccount(account);
                if (password != null && !password.isEmpty()) {
                    user.setPassword(PasswordUtil.hash(password));
                }
                user.setGender(gender);
                user.setHobby(hobby);
                user.setPhone(phone);
                user.setSecurityQuestion(securityQuestion);
                user.setSecurityAnswer(securityAnswer);

                int result = mapper.updateUser(user);
                if (result > 0) {
                    resp.getWriter().write("{\"success\":true}");
                } else {
                    resp.getWriter().write("{\"success\":false,\"message\":\"Update failed\"}");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "更新学生信息失败", e);
            try { resp.getWriter().write("{\"success\":false,\"message\":\"更新失败\"}"); } catch (IOException ignored) {}
        }
    }
}
