package com.example.servlet;
import java.io.IOException;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            User u = s.getMapper(UserMapper.class).selectByAccount(getAccount(session));
            if (u == null) { writeFail(resp, "用户不存在"); return; }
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
            writeFail(resp, "获取信息失败");
        }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        HttpSession session = requireLogin(req, resp);
        if (session == null) return;
        try (SqlSession s = openSession()) {
            User u = new User();
            u.setAccount(getAccount(session));
            u.setGender(req.getParameter("gender"));
            u.setHobby(req.getParameter("hobby"));
            u.setPhone(req.getParameter("phone"));
            s.getMapper(UserMapper.class).updateProfile(u);
            s.commit();
            if (u.getGender() != null) session.setAttribute("gender", u.getGender());
            writeSuccess(resp, "资料已更新");
        } catch (Exception e) {
            writeFail(resp, "更新资料失败");
        }
    }
}
