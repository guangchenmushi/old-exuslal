<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%><%
HttpSession _sess = request.getSession(false);
String _role = _sess != null ? (String) _sess.getAttribute("role") : null;
String ctx = request.getContextPath();
if (_role != null) { response.sendRedirect(ctx + "/index.jsp"); return; }
%><!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>登录</title>
  <link rel="stylesheet" href="<%=ctx%>/styles/ui.css">
  <script src="<%=ctx%>/scripts/app.js"></script>
</head>
<body class="ui-page">
<form id="loginForm" class="ui-card ui-fade-in" style="margin-top:40px;">
  <h2>用户登录</h2>
  <div class="form-group">
    <label>账号</label>
    <input type="text" id="account" placeholder="请输入登录账号" required>
  </div>
  <div class="form-group">
    <label>密码</label>
    <input type="password" id="password" placeholder="请输入密码" required>
  </div>
  <div class="form-group captcha-row">
    <input type="text" id="captchaInput" placeholder="计算结果" required style="flex:1;">
    <span class="captcha-question" id="captchaQuestion">? + ? = ?</span>
  </div>
  <button type="submit">登录</button>
  <div class="ui-help">
    还没有账号？ <a href="<%=ctx%>/register.jsp">去注册</a>
  </div>
  <div class="ui-help">
    忘记密码？<a href="<%=ctx%>/forgot-password.jsp">重置密码</a>
  </div>
</form>

<div class="ui-modal" id="alertModal" aria-hidden="true">
  <div class="ui-modal-overlay" data-close="true"></div>
  <div class="ui-modal-card" role="dialog" aria-modal="true" aria-labelledby="alertTitle">
    <div class="ui-modal-title" id="alertTitle">系统提示</div>
    <div class="ui-modal-text" id="alertText">...</div>
    <button type="button" class="ui-modal-btn" id="alertBtn">知道了</button>
  </div>
</div>

<!-- 业务脚本 -->
<script>
(function() {
  var captcha = generateCaptcha();
  document.getElementById('captchaQuestion').textContent = captcha.question;
  document.getElementById('captchaInput').addEventListener('focus', function() {
    if (this.value === '') { captcha = generateCaptcha(); document.getElementById('captchaQuestion').textContent = captcha.question; }
  });

  var alertModal = document.getElementById('alertModal');
  var alertTitle = document.getElementById('alertTitle');
  var alertText = document.getElementById('alertText');
  var alertBtn = document.getElementById('alertBtn');
  var alertAction = null;

  function showAlert(title, msg, action) {
    alertTitle.textContent = title || '系统提示';
    alertText.textContent = msg || '';
    alertAction = action || null;
    alertModal.classList.add('show');
    alertModal.setAttribute('aria-hidden', 'false');
  }
  function closeAlert() {
    alertModal.classList.remove('show');
    alertModal.setAttribute('aria-hidden', 'true');
    if (alertAction) alertAction();
    alertAction = null;
  }
  alertBtn.addEventListener('click', closeAlert);
  alertModal.addEventListener('click', function(e) { if (e.target && e.target.getAttribute('data-close') === 'true') closeAlert(); });
  document.addEventListener('keydown', function(e) { if (e.key === 'Escape') closeAlert(); });

  document.getElementById('loginForm').addEventListener('submit', function(e) {
    e.preventDefault();
    var account = document.getElementById('account').value.trim();
    var password = document.getElementById('password').value;
    if (!account || !password) { showAlert('提示', '请填写账号和密码'); return; }
    if (document.getElementById('captchaInput').value.trim() !== captcha.answer) {
      showAlert('提示', '验证码错误');
      captcha = generateCaptcha();
      document.getElementById('captchaQuestion').textContent = captcha.question;
      document.getElementById('captchaInput').value = '';
      return;
    }
    var formData = new URLSearchParams();
    formData.append('account', account);
    formData.append('password', password);
    showLoading('登录中...');
    fetch(CTX + '/login', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: formData })
      .then(function(r) { return r.json(); })
      .then(function(data) {
        hideLoading();
        if (data.success) {
          showAlert('登录成功', data.message || '登录成功', function() { window.location.href = CTX + '/index.jsp'; });
        } else {
          showAlert('登录失败', data.message || '账号或密码错误');
          captcha = generateCaptcha();
          document.getElementById('captchaQuestion').textContent = captcha.question;
        }
      })
      .catch(function() { hideLoading(); showAlert('错误', '网络请求失败，请重试'); });
  });
})();
</script>
<script>setRandomBg();</script>
</body>
</html>
