package com.example.servlet;
import java.io.IOException;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.MyBatisUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}"); return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            User u = s.getMapper(UserMapper.class).selectByAccount((String) session.getAttribute("account"));
            if (u == null) { resp.getWriter().print("{\"success\":false,\"message\":\"用户不存在\"}"); return; }
            StringBuilder json = new StringBuilder("{\"success\":true,\"data\":{");
            json.append("\"name\":\"").append(esc(u.getName()))
                .append("\",\"stuId\":\"").append(esc(u.getStuId()))
                .append("\",\"account\":\"").append(esc(u.getAccount()))
                .append("\",\"gender\":\"").append(esc(u.getGender()))
                .append("\",\"hobby\":\"").append(esc(u.getHobby()))
                .append("\",\"phone\":\"").append(esc(u.getPhone()))
                .append("\",\"role\":\"").append(esc(u.getRole()))
                .append("\",\"className\":\"").append(esc(u.getClassName())).append("\"}");
            resp.getWriter().print(json.toString());
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"获取信息失败\"}");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8"); resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}"); return;
        }
        try (SqlSession s = MyBatisUtil.openSession()) {
            User u = new User();
            u.setAccount((String) session.getAttribute("account"));
            u.setGender(req.getParameter("gender"));
            u.setHobby(req.getParameter("hobby"));
            u.setPhone(req.getParameter("phone"));
            s.getMapper(UserMapper.class).updateProfile(u);
            s.commit();
            if (u.getGender() != null) session.setAttribute("gender", u.getGender());
            resp.getWriter().print("{\"success\":true,\"message\":\"资料已更新\"}");
        } catch (Exception e) {
            resp.getWriter().print("{\"success\":false,\"message\":\"更新资料失败\"}");
        }
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
}
