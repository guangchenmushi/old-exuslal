package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/listStudents")
public class ListStudentsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

        try {
            HttpSession session = requireLogin(req, resp);
            if (session == null) return;
            if (!requireAdminOrTeacher(session, resp)) return;

            String stuId = req.getParameter("stuId");
            String classId = req.getParameter("classId");
            String keyword = req.getParameter("keyword");

            try (SqlSession sqlSession = openAutoCommitSession()) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                List<User> users;
                if (keyword != null && !keyword.trim().isEmpty()) {
                    users = mapper.fuzzySearch(keyword.trim(), null, null);
                } else if (classId != null && !classId.trim().isEmpty()) {
                    int cid = Integer.parseInt(classId);
                    users = mapper.selectByClassId(cid);
                } else if (stuId != null && !stuId.trim().isEmpty()) {
                    users = mapper.selectByStuId(stuId.trim());
                } else {
                    users = mapper.selectByStuId(null);
                }

                StringBuilder json = new StringBuilder(64 + users.size() * 300);
                json.append(beginJsonArray());
                for (int i = 0; i < users.size(); i++) {
                    if (i > 0) json.append(',');
                    User u = users.get(i);
                    json.append("{\"stu_id\":\"").append(esc(u.getStuId()))
                        .append("\",\"name\":\"").append(esc(u.getName()))
                        .append("\",\"account\":\"").append(esc(u.getAccount()))
                        .append("\",\"gender\":\"").append(esc(u.getGender()))
                        .append("\",\"hobby\":\"").append(esc(u.getHobby()))
                        .append("\",\"phone\":\"").append(esc(u.getPhone()))
                        .append("\"}");
                }
                json.append(endJsonArray());
                String result = json.toString();
                resp.setContentLength(result.getBytes("UTF-8").length);
                out.print(result);
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "查询失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }
}