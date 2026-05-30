package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/forgotPassword")
public class ForgotPasswordServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ForgotPasswordServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String account = req.getParameter("account");
            String securityQuestion = req.getParameter("securityQuestion");
            String securityAnswer = req.getParameter("securityAnswer");
            String newPassword = req.getParameter("newPassword");

            if (account == null || securityQuestion == null || securityAnswer == null || newPassword == null ||
                    account.isEmpty() || securityQuestion.isEmpty() || securityAnswer.isEmpty() ||
                    newPassword.length() < 6) {
                out.print("{\"success\": false, \"message\": \"信息不完整或密码过短\"}");
                return;
            }

            try (SqlSession sqlSession = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                User user = mapper.selectByAccount(account);
                if (user == null) {
                    out.print("{\"success\": false, \"message\": \"账号不存在\"}");
                    return;
                }
                if (!securityQuestion.equals(user.getSecurityQuestion()) ||
                        !securityAnswer.equals(user.getSecurityAnswer())) {
                    out.print("{\"success\": false, \"message\": \"密保验证失败\"}");
                    return;
                }
                int rows = mapper.updatePassword(account, PasswordUtil.hash(newPassword));
                if (rows > 0) {
                    out.print("{\"success\": true, \"message\": \"密码已重置\"}");
                } else {
                    out.print("{\"success\": false, \"message\": \"更新失败\"}");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "密码重置失败", e);
            try { out.print("{\"success\": false, \"message\": \"服务器错误，请稍后重试\"}"); } catch (Exception ignored) {}
        }
    }
}

