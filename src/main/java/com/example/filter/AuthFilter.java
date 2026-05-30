package com.example.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 越权拦截器：防止学生通过修改URL参数访问他人数据 拦截规则： - /listStudents, /addStudent, /deleteStudent,
 * /updateStudent → admin/teacher - /importExcel, /exportExcel → 仅 admin -
 * /exam/*, /grade/*, /class/*, /audit/* → admin/teacher - 学生只能访问自己的成绩
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        // 禁止缓存HTML页面，确保每次加载最新版本
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        String path = req.getRequestURI();
        String lowerPath = path.toLowerCase();
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("role") : null;

        // 旧 .html 链接重定向到 .jsp
        if (lowerPath.endsWith(".html")) {
            String jspPath = path.substring(0, path.length() - 5) + ".jsp";
            resp.sendRedirect(jspPath);
            return;
        }

        // 公开接口：登录/注册/忘记密码/静态资源/根路径
        if (lowerPath.equals(req.getContextPath() + "/") || lowerPath.equals(req.getContextPath())) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        if (lowerPath.contains("/login") || lowerPath.contains("/register") || lowerPath.contains("/forgotpassword")
                || lowerPath.contains("/forgot-password")
                || lowerPath.contains("/checklogin") || lowerPath.contains("/logout") || lowerPath.contains("/changepassword")
                || lowerPath.contains("/uploadavatar") || lowerPath.contains("/hello") || lowerPath.contains("/profile")
                || lowerPath.contains("/announcement") || lowerPath.contains("/attendance") || lowerPath.contains("/homework")
                || lowerPath.contains("/semester") || lowerPath.contains("/dashboard") || lowerPath.contains("/loginlog")
                || lowerPath.endsWith(".css") || lowerPath.endsWith(".js")
                || lowerPath.endsWith(".png") || lowerPath.endsWith(".jpg") || lowerPath.contains("/img/")
                || lowerPath.contains("/styles/") || lowerPath.contains("/uploads/")) {
            chain.doFilter(request, response);
            return;
        }

        if (lowerPath.endsWith(".jsp")) {
            if (lowerPath.contains("/login.") || lowerPath.contains("/register.")
                    || lowerPath.contains("/forgot-password.")) {
                chain.doFilter(request, response);
                return;
            }
            if (session == null || session.getAttribute("account") == null) {
                resp.sendRedirect(req.getContextPath() + "/login.jsp");
                return;
            }
            if (lowerPath.contains("/index.")) {
                chain.doFilter(request, response);
                return;
            }
            if ((lowerPath.contains("/audit-log.")
                    || lowerPath.contains("/add-student.")
                    || lowerPath.contains("/delete-student.")
                    || lowerPath.contains("/class-manage."))
                    && !"admin".equalsIgnoreCase(role)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
                return;
            }
            if ((lowerPath.contains("/query-student.")
                    || lowerPath.contains("/create-exam.")
                    || lowerPath.contains("/grade-entry.")
                    || lowerPath.contains("/grade-query.")
                    || lowerPath.contains("/teacher-schedule."))
                    && !("admin".equalsIgnoreCase(role) || "teacher".equalsIgnoreCase(role))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
                return;
            }
            if ((lowerPath.contains("/course-select.") || lowerPath.contains("/my-grades.") || lowerPath.contains("/grade-student."))
                    && !"student".equalsIgnoreCase(role)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
                return;
            }
            if (lowerPath.contains("/course-table.")
                    && !("admin".equalsIgnoreCase(role) || "teacher".equalsIgnoreCase(role) || "student".equalsIgnoreCase(role))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // 需要登录
        if (session == null || session.getAttribute("account") == null) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().print("{\"success\":false,\"message\":\"请先登录\"}");
            return;
        }

        // 学生禁止访问管理类接口
        if ("student".equalsIgnoreCase(role)) {
            if (lowerPath.contains("/gradequery")) {
                String view = req.getParameter("view");
                if (!"student".equalsIgnoreCase(view)) {
                    resp.setContentType("application/json;charset=UTF-8");
                    resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
                    return;
                }
            }
            if (lowerPath.contains("/addstudent") || lowerPath.contains("/deletestudent") || lowerPath.contains("/updatestudent")
                    || lowerPath.contains("/importexcel") || lowerPath.contains("/exportgrades") || lowerPath.contains("/exportexcel")
                    || lowerPath.contains("/classmanage") || lowerPath.contains("/exammanage")
                    || lowerPath.contains("/gradeentry") || lowerPath.contains("/auditlog")
                    || lowerPath.contains("/liststudents") || lowerPath.contains("/assignclass")
                    || lowerPath.contains("/studentsearch")) {
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
                return;
            }
        }

        // 教师禁止访问导入导出 (其余已在各自servlet中二次校验)
        if ("teacher".equalsIgnoreCase(role)) {
            if (lowerPath.contains("/auditlog") || lowerPath.contains("/courseselection")) {
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().print("{\"success\":false,\"message\":\"权限不足\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
