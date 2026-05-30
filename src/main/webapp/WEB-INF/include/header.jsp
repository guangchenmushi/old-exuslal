<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>
<%
String ctx = request.getContextPath();
HttpSession sess = request.getSession(false);
String _role = sess != null ? (String) sess.getAttribute("role") : null;
String _userName = sess != null ? (String) sess.getAttribute("userName") : null;
boolean _isAdmin = "admin".equalsIgnoreCase(_role);
boolean _isTeacher = "teacher".equalsIgnoreCase(_role);
boolean _isStudent = "student".equalsIgnoreCase(_role);
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <link rel="stylesheet" href="<%=ctx%>/styles/ui.css">
  <script src="<%=ctx%>/scripts/app.js"></script>
</head>
<body class="ui-page">
