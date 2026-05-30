package com.example.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.mapper.UserMapper;
import com.example.util.AuditUtil;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/assignClass")
public class AssignClassServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AssignClassServlet.class.getName());

    /** 批量分配班级 */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String operator = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            int classId = Integer.parseInt(req.getParameter("classId"));
            String accountsStr = req.getParameter("accounts"); // 逗号分隔
            String[] arr = accountsStr.split(",");
            List<String> accounts = new ArrayList<>();
            for (String a : arr) {
                String trimmed = a.trim();
                if (!trimmed.isEmpty()) accounts.add(trimmed);
            }
            UserMapper mapper = s.getMapper(UserMapper.class);
            mapper.batchAssignClass(accounts, classId);
            s.commit();
            AuditUtil.log(operator, "批量分配班级", "班级ID=" + classId, "批量分配" + accounts.size() + "名学生", req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"成功分配 " + accounts.size() + " 名学生\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "分配班级失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
        }
    }

    /** 单个转班 */
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }
        String operator = (String) session.getAttribute("account");
        try (SqlSession s = MyBatisUtil.openSession()) {
            String account = req.getParameter("account");
            int classId = Integer.parseInt(req.getParameter("classId"));
            s.getMapper(UserMapper.class).assignClass(account, classId);
            s.commit();
            AuditUtil.log(operator, "转班", account + "→班级" + classId, "转班", req.getRemoteAddr());
            resp.getWriter().print("{\"success\":true,\"message\":\"转班成功\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "转班失败", e);
            resp.getWriter().print("{\"success\":false,\"message\":\"操作失败\"}");
        }
    }

    /** 查询无班级学生 */
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (SqlSession s = MyBatisUtil.openSession()) {
            var list = s.getMapper(UserMapper.class).selectNoClass();
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(',');
                var u = list.get(i);
                sb.append("{\"account\":\"").append(u.getAccount()).append("\",\"name\":\"").append(u.getName())
                  .append("\",\"stuId\":\"").append(u.getStuId()).append("\"}");
            }
            sb.append("]}");
            resp.getWriter().print(sb.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"查询失败\"}");
        }
    }
}
