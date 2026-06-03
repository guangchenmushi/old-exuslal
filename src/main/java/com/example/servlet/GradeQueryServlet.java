package com.example.servlet;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

import org.apache.ibatis.session.SqlSession;

import com.example.entity.Grade;
import com.example.mapper.GradeMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/gradeQuery")
public class GradeQueryServlet extends BaseServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        String view = req.getParameter("view");
        try (SqlSession s = openSession()) {
            GradeMapper mapper = s.getMapper(GradeMapper.class);
            if (view == null) {
                writeFail(resp, "缺少参数view");
                return;
            }
            switch (view) {
                case "student" -> {
                    HttpSession session = requireLogin(req, resp);
                    if (session == null) return;
                    String account = getAccount(session);
                    List<Grade> list = mapper.selectByStudent(account);
                    writeGradeList(resp, list);
                }
                case "ranking" -> {
                    int examId = Integer.parseInt(req.getParameter("examId"));
                    List<Grade> list = mapper.selectRankedByExamId(examId);
                    writeGradeList(resp, list);
                }
                default -> {
                    int examId = Integer.parseInt(req.getParameter("examId"));
                    String stuId = req.getParameter("stuId");
                    String gender = req.getParameter("gender");
                    String classId = req.getParameter("classId");
                    List<Grade> list;
                    if ((stuId != null && !stuId.isEmpty()) || (gender != null && !gender.isEmpty())) {
                        list = mapper.selectByExamIdFiltered(examId, stuId, gender);
                    } else {
                        list = mapper.selectByExamId(examId);
                    }
                    StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
                    for (int i = 0; i < list.size(); i++) {
                        if (i > 0) sb.append(',');
                        Grade g = list.get(i);
                        sb.append("{\"id\":").append(g.getId()).append(",\"studentAccount\":\"").append(esc(g.getStudentAccount()))
                          .append("\",\"studentName\":\"").append(esc(g.getStudentName()))
                          .append("\",\"stuId\":\"").append(esc(g.getStuId()))
                          .append("\",\"score\":").append(g.getScore()).append("}");
                    }
                    sb.append("]");
                    Integer statsClassId = classId != null ? Integer.valueOf(classId) : null;
                    Grade stats = mapper.selectExamStats(examId, statsClassId);
                    if (stats != null) {
                        Double avgScoreVal = stats.getAvgScore();
                        Double passRateVal = stats.getPassRate();
                        sb.append(",\"stats\":{\"avgScore\":").append(String.format("%.1f", avgScoreVal != null ? avgScoreVal : 0.0))
                          .append(",\"passRate\":").append(String.format("%.1f", passRateVal != null ? passRateVal : 0.0)).append("}");
                    }
                    sb.append("}");
                    resp.getWriter().print(sb.toString());
                }
            }
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "查询成绩失败", e);
            writeFail(resp, "查询成绩失败");
        }
    }

    private void writeGradeList(HttpServletResponse resp, List<Grade> list) throws IOException {
        StringBuilder sb = new StringBuilder(beginJsonArray());
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            Grade g = list.get(i);
            sb.append("{\"stuId\":\"").append(esc(g.getStuId()))
              .append("\",\"studentName\":\"").append(esc(g.getStudentName()))
              .append("\",\"studentAccount\":\"").append(esc(g.getStudentAccount()))
              .append("\",\"score\":").append(g.getScore())
              .append(",\"examName\":\"").append(esc(g.getExamName()))
              .append("\",\"className\":\"").append(esc(g.getClassName())).append("\"}");
        }
        sb.append(endJsonArray());
        resp.getWriter().print(sb.toString());
    }
}
