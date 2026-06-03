package com.example.servlet;

import java.io.IOException;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.PasswordUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/updateStudent")
public class UpdateStudentServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);

        try {
            String account = req.getParameter("account");
            String password = req.getParameter("password");
            String gender = req.getParameter("gender");
            String hobby = req.getParameter("hobby");
            String phone = req.getParameter("phone");
            String securityQuestion = req.getParameter("securityQuestion");
            String securityAnswer = req.getParameter("securityAnswer");

            if (account == null || account.trim().isEmpty()) {
                writeFail(resp, "Account is required");
                return;
            }

            HttpSession session = requireLogin(req, resp);
            if (session == null) return;
            if (!requireAdminOrTeacher(session, resp)) return;

            try (SqlSession sessionDb = openAutoCommitSession()) {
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
                    writeFail(resp, "Update failed");
                }
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "更新学生信息失败", e);
            writeFail(resp, "更新失败");
        }
    }
}
