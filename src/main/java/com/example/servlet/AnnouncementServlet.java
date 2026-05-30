package com.example.servlet;
import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Announcement;
import com.example.mapper.AnnouncementMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/announcement")
public class AnnouncementServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (SqlSession s = MyBatisUtil.openSession()) {
            AnnouncementMapper mapper = s.getMapper(AnnouncementMapper.class);
            HttpSession session = req.getSession(false);
            String role = session != null ? (String) session.getAttribute("role") : null;
            List<Announcement> list = (role != null && !"admin".equals(role))
                ? mapper.selectByRole(role) : mapper.selectAll();
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Announcement a = list.get(i);
                sb.append("{\"id\":").append(a.getId())
                  .append(",\"title\":\"").append(esc(a.getTitle()))
                  .append("\",\"content\":\"").append(esc(a.getContent()))
                  .append("\",\"publisherName\":\"").append(esc(a.getPublisherName()))
                  .append("\",\"publishTime\":\"").append(a.getPublishTime())
                  .append("\",\"targetRole\":\"").append(esc(a.getTargetRole())).append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"获取公告失败\"}");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}"); return;
        }
        String role = (String) session.getAttribute("role");
        if (!"admin".equalsIgnoreCase(role)) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}"); return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            Announcement a = new Announcement();
            a.setTitle(req.getParameter("title"));
            a.setContent(req.getParameter("content"));
            a.setPublisherAccount((String) session.getAttribute("account"));
            a.setTargetRole(req.getParameter("targetRole"));
            s.getMapper(AnnouncementMapper.class).insert(a);
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"公告发布成功\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"发布公告失败\"}");
        }
    }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || !"admin".equalsIgnoreCase((String) session.getAttribute("role"))) {
            resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
            return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            s.getMapper(AnnouncementMapper.class).deleteById(Integer.parseInt(req.getParameter("id")));
            s.commit();
            resp.getWriter().print("{\"success\":true,\"message\":\"已删除\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"删除失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
