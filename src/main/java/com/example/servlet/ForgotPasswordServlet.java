package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/forgotPassword")
public class ForgotPasswordServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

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

            try (SqlSession sqlSession = openAutoCommitSession()) {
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
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "密码重置失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }
}

