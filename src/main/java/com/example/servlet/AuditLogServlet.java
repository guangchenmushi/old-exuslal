package com.example.servlet;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.AuditLog;
import com.example.mapper.AuditLogMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/auditLog")
public class AuditLogServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String role = (String) session.getAttribute("role");
        if (!"admin".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            String operator = req.getParameter("operator");
            List<AuditLog> list = operator != null ? s.getMapper(AuditLogMapper.class).selectByOperator(operator)
                    : s.getMapper(AuditLogMapper.class).selectAll();
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                AuditLog l = list.get(i);
                sb.append("{\"operatorAccount\":\"").append(esc(l.getOperatorAccount()))
                  .append("\",\"action\":\"").append(esc(l.getAction()))
                  .append("\",\"target\":\"").append(esc(l.getTarget()))
                  .append("\",\"detail\":\"").append(esc(l.getDetail()))
                  .append("\",\"time\":\"").append(l.getCreateTime() != null ? fmt.format(l.getCreateTime()) : "").append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询审计日志失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
