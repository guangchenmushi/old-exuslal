<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>重置密码</title>
    <link rel="stylesheet" href="styles/ui.css">
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page page-forgot">
<form id="forgotForm" class="ui-card ui-fade-in">
    <h2>重置密码</h2>
    <div class="form-group">
        <label>账号</label>
        <input type="text" id="account" placeholder="请输入账号" required>
    </div>
    <div class="form-group">
        <label>密保问题</label>
        <select id="securityQuestion" required>
            <option value="" disabled selected>请选择一个问题</option>
            <option value="你最喜欢的电影是？">你最喜欢的电影是？</option>
            <option value="你的小学班主任名字是？">你的小学班主任名字是？</option>
            <option value="你最喜欢的城市是？">你最喜欢的城市是？</option>
        </select>
    </div>
    <div class="form-group">
        <label>密保答案</label>
        <input type="text" id="securityAnswer" placeholder="请输入密保答案" required>
    </div>
    <div class="form-group">
        <label>新密码</label>
        <input type="password" id="newPassword" placeholder="请输入新密码" required>
    </div>
    <button type="submit">重置密码</button>
    <div class="ui-help">
        返回 <a href="login.jsp">登录</a>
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

<script>
    function getContextPath() {
        const path = window.location.pathname;
        const secondSlash = path.indexOf('/', 1);
        return secondSlash === -1 ? '' : path.substring(0, secondSlash);
    }
    const basePath = getContextPath();

    const body = document.body;
    const bgImage = window.getComputedStyle(body).backgroundImage;
    const match = bgImage.match(/url\(["']?([^"')]+)["']?\)/);
    if (match && match[1]) {
        let imgPath = match[1];
        if (!imgPath.startsWith('http') && !imgPath.startsWith('//')) {
            imgPath = imgPath.replace(/^\//, '');
            body.style.backgroundImage = `url('${basePath}/${imgPath}')`;
        }
    }

    document.querySelector('.ui-help a').href = basePath + '/login.jsp';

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

    document.getElementById('forgotForm').addEventListener('submit', function(e) {
        e.preventDefault();

        const account = document.getElementById('account').value.trim();
        const securityQuestion = document.getElementById('securityQuestion').value;
        const securityAnswer = document.getElementById('securityAnswer').value.trim();
        const newPassword = document.getElementById('newPassword').value;

        if (!account || !securityQuestion || !securityAnswer || !newPassword) {
            showAlert('请填写完整信息');
            return;
        }
        if (newPassword.length < 6) {
            showAlert('密码长度不能少于6位');
            return;
        }

        const formData = new URLSearchParams();
        formData.append('account', account);
        formData.append('securityQuestion', securityQuestion);
        formData.append('securityAnswer', securityAnswer);
        formData.append('newPassword', newPassword);

        fetch(basePath + '/forgotPassword', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData
        })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    showAlert('密码重置成功', () => {
                        window.location.href = basePath + '/login.jsp';
                    });
                } else {
                    showAlert(data.message || '操作失败');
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
