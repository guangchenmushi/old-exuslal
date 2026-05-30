package com.example.servlet;
import java.io.IOException;
import java.sql.Date;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Semester;
import com.example.mapper.SemesterMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/semester")
public class SemesterServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            java.util.List<Semester> list = s.getMapper(SemesterMapper.class).selectAll();
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Semester se = list.get(i);
                sb.append("{\"id\":").append(se.getId())
                  .append(",\"name\":\"").append(esc(se.getName()))
                  .append("\",\"startDate\":\"").append(se.getStartDate())
                  .append("\",\"endDate\":\"").append(se.getEndDate())
                  .append("\",\"isCurrent\":").append(se.getIsCurrent() != null && se.getIsCurrent()).append("}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询学期失败\"}");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8"); resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || !"admin".equalsIgnoreCase((String)session.getAttribute("role"))) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}"); return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            SemesterMapper mapper = s.getMapper(SemesterMapper.class);
            String action = req.getParameter("action");
            if ("setCurrent".equals(action)) {
                mapper.clearCurrent();
                mapper.setCurrent(Integer.parseInt(req.getParameter("id")));
            } else {
                Semester se = new Semester();
                se.setName(req.getParameter("name"));
                se.setStartDate(Date.valueOf(req.getParameter("startDate")));
                se.setEndDate(Date.valueOf(req.getParameter("endDate")));
                mapper.insert(se);
            }
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"操作成功\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
