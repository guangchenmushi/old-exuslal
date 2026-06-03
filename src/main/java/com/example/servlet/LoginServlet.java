package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.LoginLog;
import com.example.entity.User;
import com.example.mapper.LoginLogMapper;
import com.example.mapper.UserMapper;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

        try {
            String account = req.getParameter("account");
            String password = req.getParameter("password");

            if (account == null || password == null || account.isEmpty() || password.isEmpty()) {
                out.print("{\"success\": false, \"message\": \"账号密码不能为空\"}");
                return;
            }

            try (SqlSession sqlSession = openAutoCommitSession()) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                User user = mapper.selectByAccount(account);
                if (user != null) {
                    boolean match;
                    String storedPwd = user.getPassword();
                    if (storedPwd == null) {
                        match = false;
                    } else if (PasswordUtil.isHashed(storedPwd)) {
                        match = PasswordUtil.verify(password, storedPwd);
                    } else {
                        match = password.equals(storedPwd);
                        if (match) {
                            mapper.updatePassword(account, PasswordUtil.hash(password));
                            sqlSession.commit();
                        }
                    }
                    String ip = getClientIp(req);
                    if (match) {
                        logLogin(sqlSession, account, ip, true, null);
                        HttpSession session = req.getSession();
                        session.setAttribute("user", user);
                        session.setAttribute("userName", user.getName());
                        session.setAttribute("account", account);
                        session.setAttribute("stuId", user.getStuId());
                        session.setAttribute("gender", user.getGender());
                        session.setAttribute("role", user.getRole());
                        session.setAttribute("classId", user.getClassId());
                        out.print("{\"success\": true, \"message\": \"登录成功\"}");
                    } else {
                        logLogin(sqlSession, account, ip, false, "密码错误");
                        out.print("{\"success\": false, \"message\": \"账号或密码错误\"}");
                    }
                } else {
                    logLogin(null, account, getClientIp(req), false, "账号不存在");
                    out.print("{\"success\": false, \"message\": \"账号或密码错误\"}");
                }
            }
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "登录失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }

    private void logLogin(SqlSession existingSession, String account, String ip, boolean success, String failReason) {
        LoginLog log = new LoginLog();
        log.setAccount(account);
        log.setIp(ip);
        log.setSuccess(success);
        log.setFailReason(failReason);
        boolean shouldClose = (existingSession == null);
        SqlSession session = existingSession;
        if (shouldClose) {
            session = openAutoCommitSession();
        }
        try {
            if (session != null) {
                session.getMapper(LoginLogMapper.class).insert(log);
            }
        } catch (Exception e) {
            getLogger().log(Level.WARNING, "记录登录日志失败", e);
        } finally {
            if (shouldClose && session != null) {
                session.close();
            }
        }
    }
}