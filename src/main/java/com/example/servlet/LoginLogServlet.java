package com.example.servlet;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.LoginLog;
import com.example.mapper.LoginLogMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/loginLog")
public class LoginLogServlet extends BaseServlet {
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    static { TIME_FMT.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai")); }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String role = getRole(session);
        String account = req.getParameter("account");
        if (!"admin".equalsIgnoreCase(role)) {
            account = getAccount(session);
        }
        try (SqlSession s = openSession()) {
            LoginLogMapper mapper = s.getMapper(LoginLogMapper.class);
            List<LoginLog> list = (account != null && !account.isEmpty())
                ? mapper.selectByAccount(account) : mapper.selectRecent(100);
            StringBuilder sb = new StringBuilder(beginJsonArray());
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
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            writeFail(resp, "查询登录日志失败");
        }
    }
}
