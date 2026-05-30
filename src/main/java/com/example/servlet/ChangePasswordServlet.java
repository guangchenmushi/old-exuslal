package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ChangePasswordServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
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

            String account = (String) session.getAttribute("account");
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

            try (SqlSession sqlSession = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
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
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "修改密码失败", e);
            try { out.print("{\"success\": false, \"message\": \"服务器错误，请稍后重试\"}"); } catch (Exception ignored) {}
        }
    }
}