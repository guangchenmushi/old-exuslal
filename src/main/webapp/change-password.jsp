<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>修改密码</title>
  <link rel="stylesheet" href="styles/ui.css">
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page page-change">
<form id="changePasswordForm" class="ui-card ui-fade-in">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>修改密码</h2>
  <div class="form-group">
    <label>旧密码 <span>*</span></label>
    <input type="password" id="oldPassword" placeholder="请输入旧密码" required>
  </div>
  <div class="form-group">
    <label>新密码 <span>*</span></label>
    <input type="password" id="newPassword" placeholder="请输入新密码" required>
    <div class="ui-error" id="newPasswordError"></div>
  </div>
  <div class="form-group">
    <label>确认新密码 <span>*</span></label>
    <input type="password" id="confirmPassword" placeholder="请确认新密码" required>
    <div class="ui-error" id="confirmPasswordError"></div>
  </div>
  <button type="submit">确认修改</button>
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
  (function() {
    function getContextPath() {
      const path = window.location.pathname;
      const secondSlash = path.indexOf('/', 1);
      return secondSlash === -1 ? '' : path.substring(0, secondSlash);
    }
    const basePath = getContextPath();

    function setRandomBackground() {
      const images = ['12.jpg', '14.jpg', '15.jpg', '16.jpg', '17.jpg', '18.jpg', '19.jpg', '20.jpg'];
      const picked = images[Math.floor(Math.random() * images.length)];
      document.body.style.backgroundImage = `url('${basePath}/img/${picked}')`;
    }

    setRandomBackground();

    fetch(basePath + '/checkLogin')
            .then(response => response.json())
            .then(data => {
              if (!data.loggedIn) {
                window.location.href = basePath + '/login.jsp';
              }
            })
            .catch(error => {
              console.error('Error:', error);
              window.location.href = basePath + '/login.jsp';
            });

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

    const newPassword = document.getElementById('newPassword');
    const confirmPassword = document.getElementById('confirmPassword');
    const newError = document.getElementById('newPasswordError');
    const confirmError = document.getElementById('confirmPasswordError');

    newPassword.addEventListener('input', function() {
      if (this.value.length > 0 && this.value.length < 6) {
        newError.textContent = '新旧密码不能相同';
      } else {
        newError.textContent = '';
      }
    });

    confirmPassword.addEventListener('input', function() {
      if (this.value !== newPassword.value) {
        confirmError.textContent = '两次输入的密码不一致';
      } else {
        confirmError.textContent = '';
      }
    });

    document.getElementById('changePasswordForm').addEventListener('submit', function(e) {
      e.preventDefault();

      const oldPwd = document.getElementById('oldPassword').value;
      const newPwd = newPassword.value;
      const confirmPwd = confirmPassword.value;

      if (!oldPwd || !newPwd || !confirmPwd) {
        showAlert('请填写所有密码字段');
        return;
      }
      if (newPwd.length < 6) {
        showAlert('密码长度不能少于6位');
        return;
      }
      if (newPwd !== confirmPwd) {
        showAlert('两次输入的密码不一致');
        return;
      }

      const formData = new URLSearchParams();
      formData.append('oldPassword', oldPwd);
      formData.append('newPassword', newPwd);

      fetch(basePath + '/changePassword', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: formData
      })
              .then(response => response.json())
              .then(data => {
                if (data.success) {
                  showAlert('密码修改成功', () => {
                    window.location.href = basePath + '/logout';
                  });
                } else {
                  showAlert(data.message || '修改失败');
                }
              })
              .catch(error => {
                console.error('Error:', error);
                showAlert('网络请求失败，请重试');
              });
    });
  })();
</script>
</body>
</html>
