<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>添加学生</title>
  <link rel="stylesheet" href="styles/ui.css">
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page page-add">
<form id="addStudentForm" class="ui-card ui-fade-in">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>添加学生</h2>
  <div class="form-group">
    <label>学号 <span>*</span></label>
    <input type="text" id="stuId" placeholder="请输入学号" required>
    <div class="ui-error" id="stuIdError"></div>
  </div>
  <div class="form-group">
    <label>姓名 <span>*</span></label>
    <input type="text" id="name" placeholder="请输入姓名" required>
  </div>
  <div class="form-group">
    <label>账号 <span>*</span></label>
    <input type="text" id="account" placeholder="请输入登录账号" required>
    <div class="ui-error" id="accountError"></div>
  </div>
  <div class="form-group">
    <label>密码 <span>*</span></label>
    <input type="password" id="password" placeholder="请设置密码" required>
    <div class="ui-error" id="passwordError"></div>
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
    <input type="text" id="hobby" placeholder="请输入爱好" required>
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
  <button type="submit">确认添加</button>
</form>

<div class="ui-modal" id="alertModal" aria-hidden="true">
  <div class="ui-modal-overlay" data-close="true"></div>
  <div class="ui-modal-card" role="dialog" aria-modal="true">
    <div class="ui-modal-title" id="alertTitle" style="font-weight: bold; margin-bottom: 12px; color: var(--text);">系统提示</div>
    <div class="ui-modal-text" id="alertText" style="color: var(--muted); margin-bottom: 14px; text-align: center;">...</div>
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

    fetch(basePath + '/checkLogin', { credentials: 'same-origin' })
            .then(res => res.json())
            .then(data => {
              if (!data.loggedIn) {
                window.location.href = basePath + '/login.jsp';
                return;
              }
              const role = (data.role || '').toLowerCase();
              if (role !== 'admin') {
                showAlert('你没有添加学生的权限');
                setTimeout(function() {
                  window.location.href = basePath + '/index.jsp';
                }, 1200);
              }
            })
            .catch(err => {
              console.error(err);
              window.location.href = basePath + '/login.jsp';
            });

    const stuId = document.getElementById('stuId');
    const account = document.getElementById('account');
    const password = document.getElementById('password');
    const stuIdError = document.getElementById('stuIdError');
    const accountError = document.getElementById('accountError');
    const passwordError = document.getElementById('passwordError');
    const securityQuestion = document.getElementById('securityQuestion');
    const securityAnswer = document.getElementById('securityAnswer');
    const hobby = document.getElementById('hobby');
    const phone = document.getElementById('phone');

    const alertModal = document.getElementById('alertModal');
    const alertText = document.getElementById('alertText');
    const alertBtn = document.getElementById('alertBtn');

    function showAlert(msg) {
      alertText.textContent = msg;
      alertModal.classList.add('show');
      alertModal.style.display = 'flex';
    }

    function closeAlert() {
      alertModal.classList.remove('show');
      alertModal.style.display = 'none';
    }

    alertBtn.addEventListener('click', closeAlert);
    alertModal.addEventListener('click', function(e) {
      if (e.target.getAttribute('data-close') === 'true') closeAlert();
    });

    stuId.addEventListener('input', function() {
      if (this.value.trim() === '') {
        stuIdError.textContent = '?0?1?1?7知道了1?7?0?2·';
      } else {
        stuIdError.textContent = '';
      }
    });

    account.addEventListener('input', function() {
      if (this.value.trim() === '') {
        accountError.textContent = '?1?7?0?0知道了1?7?0?2·';
      } else {
        accountError.textContent = '';
      }
    });

    password.addEventListener('input', function() {
      if (this.value.length > 0 && this.value.length < 6) {
        passwordError.textContent = '密码至少6位';
      } else {
        passwordError.textContent = '';
      }
    });

    document.getElementById('addStudentForm').addEventListener('submit', function(e) {
      e.preventDefault();

      const stuIdVal = stuId.value.trim();
      const nameVal = document.getElementById('name').value.trim();
      const accountVal = account.value.trim();
      const passwordVal = password.value;
      const genderVal = document.querySelector('input[name="gender"]:checked').value;
      const hobbyVal = hobby.value.trim();
      const phoneVal = phone.value.trim();
      const questionVal = securityQuestion.value;
      const answerVal = securityAnswer.value.trim();

      if (!stuIdVal || !nameVal || !accountVal || !passwordVal || !hobbyVal || !phoneVal || !questionVal || !answerVal) {
        showAlert('请填写完整信息');
        return;
      }
      const formData = new URLSearchParams();
      formData.append('stuId', stuIdVal);
      formData.append('name', nameVal);
      formData.append('account', accountVal);
      formData.append('password', passwordVal);
      formData.append('gender', genderVal);
      formData.append('hobby', hobbyVal);
      formData.append('phone', phoneVal);
      formData.append('securityQuestion', questionVal);
      formData.append('securityAnswer', answerVal);

      fetch(basePath + '/addStudent', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        credentials: 'same-origin',
        body: formData
      })
              .then(res => res.json())
              .then(data => {
                if (data.success) {
                  showAlert('添加成功');
                  document.getElementById('addStudentForm').reset();
                  stuIdError.textContent = '';
                  accountError.textContent = '';
                } else {
                  showAlert(data.message || '添加失败');
                }
              })
    });
  })();
</script>
</body>
</html>
