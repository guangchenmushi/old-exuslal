package com.example.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.AuditUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/assignClass")
public class AssignClassServlet extends BaseServlet {

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String operator = getAccount(session);
        try (SqlSession s = openSession()) {
            int classId = Integer.parseInt(req.getParameter("classId"));
            String accountsStr = req.getParameter("accounts");
            String[] arr = accountsStr.split(",");
            List<String> accounts = new ArrayList<>();
            for (String a : arr) {
                String trimmed = a.trim();
                if (!trimmed.isEmpty()) accounts.add(trimmed);
            }
            UserMapper mapper = s.getMapper(UserMapper.class);
            mapper.batchAssignClass(accounts, classId);
            s.commit();
            AuditUtil.log(operator, "批量分配班级", "班级ID=" + classId, "批量分配" + accounts.size() + "名学生", req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"成功分配 " + accounts.size() + " 名学生\"}");
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "分配班级失败", e);
            writeFail(resp, "操作失败");
        }
    }

    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String operator = getAccount(session);
        try (SqlSession s = openSession()) {
            String account = req.getParameter("account");
            int classId = Integer.parseInt(req.getParameter("classId"));
            s.getMapper(UserMapper.class).assignClass(account, classId);
            s.commit();
            AuditUtil.log(operator, "转班", account + "→班级" + classId, "转班", req.getRemoteAddr());
            writeSuccess(resp, "转班成功");
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "转班失败", e);
            writeFail(resp, "操作失败");
        }
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        try (SqlSession s = openSession()) {
            var list = s.getMapper(UserMapper.class).selectNoClass();
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                var u = list.get(i);
                sb.append("{\"account\":\"").append(esc(u.getAccount())).append("\",\"name\":\"").append(esc(u.getName()))
                  .append("\",\"stuId\":\"").append(esc(u.getStuId())).append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            writeFail(resp, "查询失败");
        }
    }
}
