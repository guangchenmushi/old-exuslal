package com.example.servlet;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.AuditLog;
import com.example.mapper.AuditLogMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/auditLog")
public class AuditLogServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdmin(session, resp)) return;
        try (SqlSession s = openSession()) {
            String operator = req.getParameter("operator");
            List<AuditLog> list = operator != null ? s.getMapper(AuditLogMapper.class).selectByOperator(operator)
                    : s.getMapper(AuditLogMapper.class).selectAll();
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                AuditLog l = list.get(i);
                sb.append("{\"operatorAccount\":\"").append(esc(l.getOperatorAccount()))
                  .append("\",\"action\":\"").append(esc(l.getAction()))
                  .append("\",\"target\":\"").append(esc(l.getTarget()))
                  .append("\",\"detail\":\"").append(esc(l.getDetail()))
                  .append("\",\"time\":\"").append(l.getCreateTime() != null ? fmt.format(l.getCreateTime()) : "").append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (RuntimeException e) {
            writeFail(resp, "查询审计日志失败");
        }
    }
}
