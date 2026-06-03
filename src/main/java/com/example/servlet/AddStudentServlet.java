package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/addStudent")
public class AddStudentServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = getJsonWriter(req, resp);

        try {
            HttpSession session = requireLogin(req, resp);
            if (session == null) return;
            if (!requireAdminOrTeacher(session, resp)) return;

            String stuId = req.getParameter("stuId");
            String name = req.getParameter("name");
            String account = req.getParameter("account");
            String password = req.getParameter("password");
            String gender = req.getParameter("gender");
            String hobby = req.getParameter("hobby");
            String phone = req.getParameter("phone");
            String securityQuestion = req.getParameter("securityQuestion");
            String securityAnswer = req.getParameter("securityAnswer");

            if (stuId == null || name == null || account == null || password == null ||
                    hobby == null || phone == null || securityQuestion == null || securityAnswer == null ||
                    stuId.isEmpty() || name.isEmpty() || account.isEmpty() ||
                    hobby.isEmpty() || phone.isEmpty() ||
                    securityQuestion.isEmpty() || securityAnswer.isEmpty() ||
                    password.length() < 6) {
                out.print("{\"success\": false, \"message\": \"信息不完整或密码过短\"}");
                return;
            }

            try (SqlSession sqlSession = openAutoCommitSession()) {
                UserMapper mapper = sqlSession.getMapper(UserMapper.class);
                User exist = mapper.selectByStuIdOrAccount(stuId, account);
                if (exist != null) {
                    if (stuId.equals(exist.getStuId())) {
                        out.print("{\"success\": false, \"message\": \"学号已存在\"}");
                    } else {
                        out.print("{\"success\": false, \"message\": \"账号已存在\"}");
                    }
                    return;
                }
                User user = new User();
                user.setStuId(stuId);
                user.setName(name);
                user.setAccount(account);
                user.setPassword(PasswordUtil.hash(password));
                user.setGender(gender);
                user.setHobby(hobby);
                user.setPhone(phone);
                user.setSecurityQuestion(securityQuestion);
                user.setSecurityAnswer(securityAnswer);
                user.setRole("student");
                int rows = mapper.insertUser(user);
                if (rows > 0) {
                    out.print("{\"success\": true, \"message\": \"添加成功\"}");
                } else {
                    out.print("{\"success\": false, \"message\": \"添加失败\"}");
                }
            }
        } catch (RuntimeException e) {
            getLogger().log(Level.SEVERE, "添加学生失败", e);
            writeFail(resp, "服务器错误，请稍后重试");
        }
    }
}