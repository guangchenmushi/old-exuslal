package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.ClassInfo;
import com.example.mapper.ClassMapper;
import com.example.util.AuditUtil;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/classManage")
public class ClassManageServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ClassManageServlet.class.getName());

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        try (SqlSession s = MyBatisUtil.openSession()) {
            List<ClassInfo> list = s.getMapper(ClassMapper.class).selectAll();
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                ClassInfo c = list.get(i);
                sb.append("{\"id\":").append(c.getId()).append(",\"className\":\"").append(esc(c.getClassName()))
                  .append("\",\"grade\":\"").append(esc(c.getGrade()))
                  .append("\",\"major\":\"").append(esc(c.getMajor())).append("\"}");
            }
            sb.append("]}");
            out.print(sb.toString());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "查询班级失败", e);
            out.print("{\"success\":false,\"message\":\"查询失败\"}");
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            out.print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String account = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            ClassInfo c = new ClassInfo();
            c.setClassName(req.getParameter("className"));
            c.setGrade(req.getParameter("grade"));
            c.setMajor(req.getParameter("major"));
            s.getMapper(ClassMapper.class).insertClass(c);
            s.commit();
            AuditUtil.log(account, "创建班级", c.getClassName(), "创建班级", req.getRemoteAddr());
            out.print("{\"success\":true,\"message\":\"班级创建成功\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "创建班级失败", e);
            out.print("{\"success\":false,\"message\":\"创建失败\"}");
        }
    }

    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            out.print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String account = (String) session.getAttribute("account");
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            try (SqlSession s = MyBatisUtil.openSession()) {
                ClassInfo c = s.getMapper(ClassMapper.class).selectById(id);
                s.getMapper(ClassMapper.class).deleteById(id);
                s.commit();
                AuditUtil.log(account, "删除班级", c != null ? c.getClassName() : "id=" + id, "删除班级", req.getRemoteAddr());
                out.print("{\"success\":true,\"message\":\"删除成功\"}");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "删除班级失败", e);
            out.print("{\"success\":false,\"message\":\"删除失败\"}");
        }
    }

    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
