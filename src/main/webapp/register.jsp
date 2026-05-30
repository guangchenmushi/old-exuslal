<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册</title>
    <link rel="stylesheet" href="styles/ui.css">
</head>
<body class="ui-page page-register">
<form id="registerForm" class="ui-card ui-fade-in">
    <h2>用户注册</h2>
    <div class="form-group">
        <label>学号 <span>*</span></label>
        <input type="text" id="stuId" placeholder="请输入学号" required>
    </div>
    <div class="form-group">
        <label>姓名 <span>*</span></label>
        <input type="text" id="name" placeholder="请输入姓名" required>
    </div>
    <div class="form-group">
        <label>账号 <span>*</span></label>
        <input type="text" id="account" placeholder="请输入登录账号" required>
    </div>
    <div class="form-group">
        <label>密码 <span>*</span></label>
        <input type="password" id="password" placeholder="请设置密码" required>
        <div class="pwd-strength" id="pwdStrength"><div class="bar"></div><div class="bar"></div><div class="bar"></div><div class="bar"></div><div class="bar"></div><span class="label" id="pwdStrengthLabel">请输入密码</span></div>
    </div>
    <div class="form-group">
        <label>性别 <span>*</span></label>
        <div class="ui-radio-group">
            <label><input type="radio" name="gender" value="男" checked> 男</label>
            <label><input type="radio" name="gender" value="女"> 女</label>
            <label><input type="radio" name="gender" value="保密"> 保密</label>
        </div>
    </div>
    <div class="form-group">
        <label>爱好 <span>*</span></label>
        <input type="text" id="hobby" placeholder="请输入你的爱好" required>
    </div>
    <div class="form-group">
        <label>电话 <span>*</span></label>
        <input type="text" id="phone" placeholder="请输入电话" required>
    </div>
    <div class="form-group">
        <label>密保问题 <span>*</span></label>
        <select id="securityQuestion" required>
            <option value="" disabled selected>请选择一个问题</option>
            <option value="你最喜欢的电影是？">你最喜欢的电影是？</option>
            <option value="你的小学班主任名字是？">你的小学班主任名字是？</option>
            <option value="你最喜欢的城市是？">你最喜欢的城市是？</option>
        </select>
    </div>
    <div class="form-group">
        <label>密保答案 <span>*</span></label>
        <input type="text" id="securityAnswer" placeholder="请输入密保答案" required>
    </div>
    <button type="submit">注册</button>
    <div class="ui-help">
        已有账号？<a href="login.jsp">去登录</a>
    </div>
</form>

<div class="ui-modal" id="alertModal" aria-hidden="true">
  <div class="ui-modal-overlay" data-close="true"></div>
  <div class="ui-modal-card" role="dialog" aria-modal="true">
    <div class="ui-modal-title" style="font-weight: bold; margin-bottom: 12px; color: var(--text);">系统提示</div>
    <div class="ui-modal-text" id="alertText" style="color: var(--muted); margin-bottom: 20px; text-align: center;">...</div>
    <button type="button" class="ui-modal-btn" id="alertBtn" style="width: 100%; border: none; padding: 8px; border-radius: 8px; background: var(--primary); color: #fff; cursor: pointer;">知道了</button>
  </div>
</div>

<script src="scripts/app.js"></script>
<script>
    setRandomBg();

    document.querySelector('.ui-help a').href = basePath + '/login.html';

    const alertModal = document.getElementById('alertModal');
    const alertText = document.getElementById('alertText');
    const alertBtn = document.getElementById('alertBtn');
    let alertAction = null;

    function showAlert(msg, action) {
      alertText.textContent = msg;
      alertAction = action;
      alertModal.classList.add('show');
    }

    function closeAlert() {
      alertModal.classList.remove('show');
      if (alertAction) alertAction();
      alertAction = null;
    }

    alertBtn.addEventListener('click', closeAlert);
    alertModal.addEventListener('click', function(e) {
      if (e.target.getAttribute('data-close') === 'true') closeAlert();
    });

    // 密码强度实时检测
    document.getElementById('password').addEventListener('input', function() {
      var strength = checkPwdStrength(this.value);
      var bars = document.querySelectorAll('#pwdStrength .bar');
      bars.forEach(function(b, i) { b.classList.toggle('active', i < strength.level); b.style.setProperty('--bar-color', strength.color); });
      document.getElementById('pwdStrengthLabel').textContent = strength.text;
      document.getElementById('pwdStrengthLabel').style.color = strength.color;
    });

    document.getElementById('registerForm').addEventListener('submit', function(e) {
        e.preventDefault();

        const stuId = document.getElementById('stuId').value.trim();
        const name = document.getElementById('name').value.trim();
        const account = document.getElementById('account').value.trim();
        const password = document.getElementById('password').value;
        const gender = document.querySelector('input[name="gender"]:checked').value;
        const hobby = document.getElementById('hobby').value.trim();
        const phone = document.getElementById('phone').value.trim();
        const securityQuestion = document.getElementById('securityQuestion').value;
        const securityAnswer = document.getElementById('securityAnswer').value.trim();

        if (!stuId || !name || !account || !password || !hobby || !phone ||
            !securityQuestion || !securityAnswer) {
            showAlert('请填写完整信息');
            return;
        }
        if (password.length < 6) {
            showAlert('密码长度不能少于6位');
            return;
        }

        const formData = new URLSearchParams();
        formData.append('stuId', stuId);
        formData.append('name', name);
        formData.append('account', account);
        formData.append('password', password);
        formData.append('gender', gender);
        formData.append('hobby', hobby);
        formData.append('phone', phone);
        formData.append('securityQuestion', securityQuestion);
        formData.append('securityAnswer', securityAnswer);

        fetch(basePath + '/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData
        })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    showAlert('注册成功', function() {
                        window.location.href = basePath + '/login.html';
                    });
                } else {
                    showAlert(data.message || '注册失败');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                showAlert('网络请求失败，请重试');
            });
    });
</script>
</body>
</html>
