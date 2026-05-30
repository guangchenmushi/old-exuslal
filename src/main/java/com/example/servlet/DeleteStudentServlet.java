package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.AuditUtil;
import com.example.util.MyBatisUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/deleteStudent")
public class DeleteStudentServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(DeleteStudentServlet.class.getName());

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
            String role = (String) session.getAttribute("role");
            if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                out.print("{\"success\": false, \"message\": \"权限不足\"}");
                return;
            }

            String currentAccount = (String) session.getAttribute("account");
            String accountToDelete = req.getParameter("account");

            if (accountToDelete == null || accountToDelete.isEmpty()) {
                out.print("{\"success\": false, \"message\": \"未指定要删除的学生\"}");
                return;
            }
            if (accountToDelete.equals(currentAccount)) {
                out.print("{\"success\": false, \"message\": \"不能删除当前登录的账号\"}");
                return;
            }

            try (SqlSession sqlSession = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                int rows = mapper.deleteByAccount(accountToDelete);
                if (rows > 0) {
                    AuditUtil.log(currentAccount, "删除学生", accountToDelete, "删除学生", req.getRemoteAddr());
                    out.print("{\"success\": true, \"message\": \"删除成功\"}");
                } else {
                    out.print("{\"success\": false, \"message\": \"账号不存在\"}");
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "删除学生失败", e);
            try { out.print("{\"success\": false, \"message\": \"服务器错误，请稍后重试\"}"); } catch (Exception ignored) {}
        }
    }
}