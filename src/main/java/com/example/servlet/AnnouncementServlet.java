package com.example.servlet;
import java.io.IOException;
import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Announcement;
import com.example.mapper.AnnouncementMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/announcement")
public class AnnouncementServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        try (SqlSession s = openSession()) {
            AnnouncementMapper mapper = s.getMapper(AnnouncementMapper.class);
            HttpSession session = req.getSession(false);
            String role = session != null ? (String) session.getAttribute("role") : null;
            List<Announcement> list = (role != null && !"admin".equals(role))
                ? mapper.selectByRole(role) : mapper.selectAll();
            StringBuilder sb = new StringBuilder(beginJsonArray());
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
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (RuntimeException e) {
            writeFail(resp, "获取公告失败");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdmin(session, resp)) return;
        try (SqlSession s = openSession()) {
            Announcement a = new Announcement();
            a.setTitle(req.getParameter("title"));
            a.setContent(req.getParameter("content"));
            a.setPublisherAccount(getAccount(session));
            a.setTargetRole(req.getParameter("targetRole"));
            s.getMapper(AnnouncementMapper.class).insert(a);
            s.commit();
            writeSuccess(resp, "公告发布成功");
        } catch (RuntimeException e) {
            writeFail(resp, "发布公告失败");
        }
    }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdmin(session, resp)) return;
        try (SqlSession s = openSession()) {
            int id = Integer.parseInt(req.getParameter("id"));
            s.getMapper(AnnouncementMapper.class).deleteById(id);
            s.commit();
            writeSuccess(resp, "已删除");
        } catch (RuntimeException e) {
            writeFail(resp, "删除失败");
        }
    }
}
