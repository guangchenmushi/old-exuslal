package com.example.servlet;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.LoginLog;
import com.example.mapper.LoginLogMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/loginLog")
public class LoginLogServlet extends HttpServlet {
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    static { TIME_FMT.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai")); }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String role = (String) session.getAttribute("role");
        String account = req.getParameter("account");
        // 非管理员只能查看自己的登录日志
        if (!"admin".equalsIgnoreCase(role)) {
            account = (String) session.getAttribute("account");
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            LoginLogMapper mapper = s.getMapper(LoginLogMapper.class);
            List<LoginLog> list = (account != null && !account.isEmpty())
                ? mapper.selectByAccount(account) : mapper.selectRecent(100);
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                LoginLog l = list.get(i);
                String timeStr = l.getLoginTime() != null
                    ? TIME_FMT.format(l.getLoginTime()) : "";
                sb.append("{\"account\":\"").append(esc(l.getAccount()))
                  .append("\",\"ip\":\"").append(esc(l.getIp()))
                  .append("\",\"time\":\"").append(timeStr)
                  .append("\",\"success\":").append(l.getSuccess() != null && l.getSuccess())
                  .append(",\"failReason\":\"").append(esc(l.getFailReason())).append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询登录日志失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
