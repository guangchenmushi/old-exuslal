package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.AuditUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/deleteStudent")
public class DeleteStudentServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

        try {
            HttpSession session = requireLogin(req, resp);
            if (session == null) return;
            if (!requireAdminOrTeacher(session, resp)) return;

            String currentAccount = getAccount(session);
            String accountToDelete = req.getParameter("account");

            if (accountToDelete == null || accountToDelete.isEmpty()) {
                out.print("{\"success\": false, \"message\": \"未指定要删除的学生\"}");
                return;
            }
            if (accountToDelete.equals(currentAccount)) {
                out.print("{\"success\": false, \"message\": \"不能删除当前登录的账号\"}");
                return;
            }

            try (SqlSession sqlSession = openAutoCommitSession()) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                int rows = mapper.deleteByAccount(accountToDelete);
                if (rows > 0) {
                    AuditUtil.log(currentAccount, "删除学生", accountToDelete, "删除学生", req.getRemoteAddr());
                    out.print("{\"success\": true, \"message\": \"删除成功\"}");
                } else {
                    out.print("{\"success\": false, \"message\": \"账号不存在\"}");
                }
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "删除学生失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }
}