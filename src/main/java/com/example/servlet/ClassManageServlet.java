package com.example.servlet;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.ClassInfo;
import com.example.mapper.ClassMapper;
import com.example.util.AuditUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/classManage")
public class ClassManageServlet extends BaseServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        try (SqlSession s = openSession()) {
            List<ClassInfo> list = s.getMapper(ClassMapper.class).selectAll();
            StringBuilder sb = new StringBuilder(beginJsonArray());
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                ClassInfo c = list.get(i);
                sb.append("{\"id\":").append(c.getId()).append(",\"className\":\"").append(esc(c.getClassName()))
                  .append("\",\"grade\":\"").append(esc(c.getGrade()))
                  .append("\",\"major\":\"").append(esc(c.getMajor())).append("\"}");
            }
            sb.append(endJsonArray());
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "查询班级失败", e);
            writeFail(resp, "查询失败");
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String account = getAccount(session);
        try (SqlSession s = openSession()) {
            ClassInfo c = new ClassInfo();
            c.setClassName(req.getParameter("className"));
            c.setGrade(req.getParameter("grade"));
            c.setMajor(req.getParameter("major"));
            s.getMapper(ClassMapper.class).insertClass(c);
            s.commit();
            AuditUtil.log(account, "创建班级", c.getClassName(), "创建班级", req.getRemoteAddr());
            writeSuccess(resp, "班级创建成功");
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "创建班级失败", e);
            writeFail(resp, "创建失败");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        String account = getAccount(session);
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            try (SqlSession s = openSession()) {
                ClassInfo c = s.getMapper(ClassMapper.class).selectById(id);
                s.getMapper(ClassMapper.class).deleteById(id);
                s.commit();
                AuditUtil.log(account, "删除班级", c != null ? c.getClassName() : "id=" + id, "删除班级", req.getRemoteAddr());
                writeSuccess(resp, "删除成功");
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "删除班级失败", e);
            writeFail(resp, "删除失败");
        }
    }
}
