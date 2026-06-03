package com.example.servlet;
import java.io.IOException;
import java.sql.Date;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Semester;
import com.example.mapper.SemesterMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/semester")
public class SemesterServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            java.util.List<Semester> list = s.getMapper(SemesterMapper.class).selectAll();
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                Semester se = list.get(i);
                sb.append("{\"id\":").append(se.getId())
                  .append(",\"name\":\"").append(esc(se.getName()))
                  .append("\",\"startDate\":\"").append(se.getStartDate())
                  .append("\",\"endDate\":\"").append(se.getEndDate())
                  .append("\",\"isCurrent\":").append(se.getIsCurrent() != null && se.getIsCurrent()).append("}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (RuntimeException e) {
            writeFail(resp, "查询学期失败");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        if (!requireAdmin(session, resp)) return;
        try (SqlSession s = openSession()) {
            SemesterMapper mapper = s.getMapper(SemesterMapper.class);
            String action = req.getParameter("action");
            if ("setCurrent".equals(action)) {
                mapper.clearCurrent();
                int id = Integer.parseInt(req.getParameter("id"));
                mapper.setCurrent(id);
            } else {
                Semester se = new Semester();
                se.setName(req.getParameter("name"));
                se.setStartDate(Date.valueOf(req.getParameter("startDate")));
                se.setEndDate(Date.valueOf(req.getParameter("endDate")));
                mapper.insert(se);
            }
            s.commit();
            writeSuccess(resp, "操作成功");
        } catch (RuntimeException e) {
            writeFail(resp, "操作失败");
        }
    }
}
