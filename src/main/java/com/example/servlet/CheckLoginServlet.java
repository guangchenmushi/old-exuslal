package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;

import com.example.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkLogin")
public class CheckLoginServlet extends HttpServlet {

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            StringBuilder json = new StringBuilder();
            json.append("{\"loggedIn\": true,");
            json.append("\"user\":\"").append(esc(user.getName())).append("\",");
            json.append("\"account\":\"").append(esc(user.getAccount())).append("\",");
            json.append("\"avatar\":\"").append(esc(user.getAvatar())).append("\",");
            json.append("\"role\":\"").append(esc(user.getRole())).append("\",");
            json.append("\"classId\":").append(user.getClassId() != null ? user.getClassId() : "null").append(",");
            json.append("\"className\":\"").append(esc(user.getClassName())).append("\"}");
            out.print(json.toString());
        } else {
            out.print("{\"loggedIn\": false}");
        }
    }
}