package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/changePassword")
public class ChangePasswordServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

        try {
            HttpSession session = requireLogin(req, resp);
            if (session == null) return;

            String account = getAccount(session);
            String oldPassword = req.getParameter("oldPassword");
            String newPassword = req.getParameter("newPassword");

            if (oldPassword == null || newPassword == null ||
                    oldPassword.isEmpty() || newPassword.length() < 6) {
                out.print("{\"success\": false, \"message\": \"原密码或新密码格式不正确\"}");
                return;
            }
            if (oldPassword.equals(newPassword)) {
                out.print("{\"success\": false, \"message\": \"新密码不能与原密码相同\"}");
                return;
            }

            try (SqlSession sqlSession = openAutoCommitSession()) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                com.example.entity.User user = mapper.selectByAccount(account);
                if (user == null) {
                    out.print("{\"success\": false, \"message\": \"用户不存在\"}");
                    return;
                }
                String storedPwd = user.getPassword();
                boolean oldMatch;
                if (PasswordUtil.isHashed(storedPwd)) {
                    oldMatch = PasswordUtil.verify(oldPassword, storedPwd);
                } else {
                    oldMatch = oldPassword.equals(storedPwd);
                }
                if (!oldMatch) {
                    out.print("{\"success\": false, \"message\": \"原密码错误\"}");
                    return;
                }
                int rows = mapper.updatePassword(account, PasswordUtil.hash(newPassword));
                if (rows > 0) {
                    out.print("{\"success\": true, \"message\": \"密码修改成功\"}");
                } else {
                    out.print("{\"success\": false, \"message\": \"更新失败\"}");
                }
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "修改密码失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }
}