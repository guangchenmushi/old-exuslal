package com.example.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Logger;

import org.apache.ibatis.session.SqlSession;

import com.example.util.MyBatisUtil;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 所有 API Servlet 的基类，提供通用方法，消除重复代码。
 *
 * 子类可直接调用：
 * <pre>
 *   requireLogin(req, resp)       // 检查登录，未登录自动返回JSON
 *   requireRole(session, resp, "admin", "teacher") // 角色校验
 *   requireAdmin(session, resp)    // 仅管理员
 *   getAccount(session)            // 获取当前账号
 *   writeSuccess(resp, msg)        // {"success":true,"message":"..."}
 *   writeFail(resp, msg)           // {"success":false,"message":"..."}
 *   esc(s)                         // JSON 字符串转义
 *   openSession()                  // SqlSession 快捷获取
 *   beginJsonArray()               // {"success":true,"data":[
 *   endJsonArray()                 // ]}
 *   getClientIp(req)               // 获取客户端 IP
 * </pre>
 */
public abstract class BaseServlet extends HttpServlet {

    /**
     * 获取当前类的日志记录器（非静态，以便子类继承时自动获得正确的类名）
     */
    protected Logger getLogger() {
        return Logger.getLogger(getClass().getName());
    }

    // ==================== 请求响应设置 ====================

    /**
     * 设置请求编码和响应类型为 JSON
     */
    protected void setupJson(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
    }

    /**
     * setupJson + 获取 PrintWriter
     */
    protected PrintWriter getJsonWriter(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setupJson(req, resp);
        return resp.getWriter();
    }

    // ==================== 登录检查 ====================

    /**
     * 检查用户是否已登录，未登录则自动返回 JSON 错误并返回 null
     */
    protected HttpSession requireLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            writeFail(resp, "请先登录");
            return null;
        }
        return session;
    }

    // ==================== 角色权限检查 ====================

    /**
     * 检查当前用户角色是否为指定角色之一
     */
    protected boolean requireRole(HttpSession session, HttpServletResponse resp, String... roles) throws IOException {
        String role = (String) session.getAttribute("role");
        if (role == null) {
            writeFail(resp, "权限不足");
            return false;
        }
        for (String r : roles) {
            if (r.equalsIgnoreCase(role)) return true;
        }
        writeFail(resp, "权限不足");
        return false;
    }

    /**
     * 要求管理员或教师角色
     */
    protected boolean requireAdminOrTeacher(HttpSession session, HttpServletResponse resp) throws IOException {
        return requireRole(session, resp, "admin", "teacher");
    }

    /**
     * 要求管理员角色
     */
    protected boolean requireAdmin(HttpSession session, HttpServletResponse resp) throws IOException {
        return requireRole(session, resp, "admin");
    }

    /**
     * 要求学生角色
     */
    protected boolean requireStudent(HttpSession session, HttpServletResponse resp) throws IOException {
        return requireRole(session, resp, "student");
    }

    // ==================== 当前用户信息 ====================

    /**
     * 获取当前登录账号
     */
    protected String getAccount(HttpSession session) {
        return (String) session.getAttribute("account");
    }

    /**
     * 获取当前用户角色
     */
    protected String getRole(HttpSession session) {
        return (String) session.getAttribute("role");
    }

    // ==================== JSON 响应快捷方法 ====================

    /**
     * 返回成功响应
     */
    protected void writeSuccess(HttpServletResponse resp, String message) throws IOException {
        resp.getWriter().print("{\"success\":true,\"message\":\"" + esc(message) + "\"}");
    }

    /**
     * 返回失败响应
     */
    protected void writeFail(HttpServletResponse resp, String message) throws IOException {
        resp.getWriter().print("{\"success\":false,\"message\":\"" + esc(message) + "\"}");
    }

    /**
     * 返回带数据的成功响应（单个对象JSON字符串，不含外层花括号）
     * 例如：writeData(resp, "\"name\":\"张三\"")
     * 结果: {"success":true,"data":{"name":"张三"}}
     */
    protected void writeData(HttpServletResponse resp, String dataJson) throws IOException {
        resp.getWriter().print("{\"success\":true,\"data\":{" + dataJson + "}}");
    }

    /**
     * 开始一个 JSON 数组响应: {"success":true,"data":[
     */
    protected String beginJsonArray() {
        return "{\"success\":true,\"data\":[";
    }

    /**
     * 结束一个 JSON 数组响应: ]}
     */
    protected String endJsonArray() {
        return "]}";
    }

    // ==================== MyBatis 快捷方法 ====================

    /**
     * 获取 MyBatis SqlSession（需手动 s.commit() 后关闭）
     */
    protected SqlSession openSession() {
        return MyBatisUtil.openSession();
    }

    /**
     * 获取自动提交的 SqlSession
     */
    protected SqlSession openAutoCommitSession() {
        return MyBatisUtil.getSqlSessionFactory().openSession(true);
    }

    // ==================== JSON 字符串转义 ====================

    /**
     * JSON 字符串转义，统一处理反斜杠、引号、换行等特殊字符
     */
    protected String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // ==================== 工具方法 ====================

    /**
     * 获取客户端真实 IP（支持反向代理）
     */
    protected String getClientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        return (ip != null && !ip.isEmpty()) ? ip : req.getRemoteAddr();
    }
}
