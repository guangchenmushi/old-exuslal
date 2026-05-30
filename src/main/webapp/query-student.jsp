<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>查询学生</title>
  <link rel="stylesheet" href="styles/ui.css">
  <style>
    .ui-scroll {
      min-height: 520px; /* 账号班级?1?7?1?2?0?2课程名称确认新密码0?2?学号话?*/
    }
    .hide-action .col-action {
      display: none;
    }
  </style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page page-query">
<div class="ui-card ui-wide ui-fade-in">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
  <h2>查询学生信息</h2>
  <div class="ui-toolbar">
    <input type="text" id="keywordInput" placeholder="姓名/学号模糊搜索" style="flex:2">
    <select id="genderFilter" style="flex:1;padding:8px;border-radius:8px;border:1px solid var(--border);">
      <option value="">全部性别</option>
      <option value="男">男</option>
      <option value="女">女</option>
    </select>
    <button id="searchBtn" class="ui-btn--primary">搜索</button>
    <button id="resetBtn" class="ui-btn--ghost">重置</button>
    <button id="exportExcelBtn" class="ui-btn--ghost" style="margin-left:auto;border-color:#10b981;color:#10b981;">导出</button>
    <button id="importExcelBtn" class="ui-btn--ghost" style="border-color:#3b82f6;color:#3b82f6;">导入</button>
  </div>
  <div class="ui-scroll">
    <table class="ui-table">
      <thead>
      <tr>
        <th>学号</th>
        <th>姓名</th>
        <th>账号</th>
        <th>性别</th>
        <th>爱好</th>
        <th>电话</th>
        <th>密保问题</th>
        <th class="col-action">操作</th>
      </tr>
      </thead>
      <tbody id="resultBody"></tbody>
    </table>
  </div>
  <div class="ui-error" id="statusText"></div>
  <div id="pagination" style="display: none; justify-content: center; gap: 8px; margin-top: 16px;">
    <button id="prevPage" class="ui-btn--ghost" style="padding: 4px 10px; width: auto; border-radius: 6px; font-size: 13px;">上一页</button>
    <span id="pageInfo" style="align-self: center; font-size: 14px; color: var(--muted);">1 / 1</span>
    <button id="nextPage" class="ui-btn--ghost" style="padding: 4px 10px; width: auto; border-radius: 6px; font-size: 13px;">下一页</button>
  </div>
</div>

<div class="ui-modal" id="alertModal" aria-hidden="true">
  <div class="ui-modal-overlay" data-close="true"></div>
  <div class="ui-modal-card" role="dialog" aria-modal="true" style="width: min(92vw, 360px);">
    <div class="ui-modal-title" style="font-weight: bold; margin-bottom: 12px; color: var(--text);">系统提示</div>
    <div class="ui-modal-text" id="alertText" style="color: var(--muted); margin-bottom: 20px; text-align: center;">...</div>
    <button type="button" class="ui-modal-btn" id="alertBtn" style="width: 100%; border: none; padding: 8px; border-radius: 8px; background: var(--primary); color: #fff; cursor: pointer;">知道了</button>
  </div>
</div>

<div class="ui-modal" id="editModal" aria-hidden="true">
  <div class="ui-modal-overlay" data-close="true"></div>
  <div class="ui-modal-card" role="dialog" aria-modal="true" style="width: min(92vw, 400px);">
    <div class="ui-modal-title" style="font-weight: bold; margin-bottom: 12px; color: var(--text);">编辑学生</div>
    <div style="text-align: left; margin-bottom: 16px;">
      <label style="font-size: 14px; font-weight: bold; display: block; margin-bottom: 4px;">选择编辑字段<span style="color:var(--danger)">*</span></label>
      <select id="editFieldSelect" style="width: 100%; padding: 8px; border-radius: 6px; border: 1px solid var(--border); box-sizing: border-box; margin-bottom: 12px; height: 38px; outline: none; font-size: 14px;">
        <option value="gender">性别</option>
        <option value="hobby">爱好</option>
        <option value="phone">电话</option>
        <option value="securityQuestion">密保问题</option>
        <option value="securityAnswer">密保答案</option>
        <option value="password">密码</option>
      </select>
      <label style="font-size: 14px; font-weight: bold; display: block; margin-bottom: 4px;">新值<span style="color:var(--danger)">*</span></label>
      <input type="text" id="editFieldValue" style="width: 100%; padding: 8px; border-radius: 6px; border: 1px solid var(--border); box-sizing: border-box; margin-bottom: 12px; height: 38px;">
      <input type="hidden" id="editAccount">
    </div>
    <div style="display: flex; gap: 10px;">
      <button type="button" id="saveEditBtn" style="flex: 1; padding: 8px; border-radius: 8px; border: none; background: var(--primary); color: #fff; cursor: pointer; font-weight: bold;">保存</button>
      <button type="button" id="cancelEditBtn" style="flex: 1; padding: 8px; border-radius: 8px; border: 1px solid var(--border); background: rgba(255,255,255,0.8); color: var(--text); cursor: pointer;">取消</button>
    </div>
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

    // ?保存0?0?0?2班级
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

    const statusText = document.getElementById('statusText');
    const resultBody = document.getElementById('resultBody');

    let allData = [];
    let currentPage = 1;
    const pageSize = 10;
    let currentRole = 'student';
    let currentEditStudent = {};

    // --- 班级学号话?Excel 保存0?6· ---
    document.getElementById('exportExcelBtn').addEventListener('click', () => {
      if (!canExportImport(currentRole)) {
        showAlert('你没有导出的权限');
        return;
      }
      window.location.href = basePath + '/exportExcel';
    });

    // --- 班级学号话?Excel 保存0?6· ---
    const excelInput = document.createElement('input');
    excelInput.type = 'file';
    excelInput.accept = '.xlsx, .xls';
    excelInput.style.display = 'none';
    document.body.appendChild(excelInput);

    document.getElementById('importExcelBtn').addEventListener('click', () => {
      if (!canExportImport(currentRole)) {
        showAlert('你没有导入的权限');
        return;
      }
      excelInput.click();
    });

    excelInput.addEventListener('change', () => {
      if (excelInput.files.length === 0) return;

      const file = excelInput.files[0];
      const formData = new FormData();
      formData.append('file', file);

      statusText.textContent = '正在导入...';

      fetch(basePath + '/importExcel', {
        method: 'POST',
        credentials: 'same-origin',
        body: formData
      })
              .then(res => res.json())
              .then(data => {
                if (data.success) {
                  showAlert(data.message || '导入成功');
                  fetchStudents();
                } else {
                  showAlert(data.message || '导入失败');
                }
              })
              .catch(err => {
                console.error(err);
                showAlert('导入失败，请重试');
              })
              .finally(() => {
                excelInput.value = ''; // 清空输入
              });
    });

    const prevPageBtn = document.getElementById('prevPage');
    const nextPageBtn = document.getElementById('nextPage');
    const pageInfoSpan = document.getElementById('pageInfo');
    const paginationContainer = document.getElementById('pagination');

    const alertModal = document.getElementById('alertModal');
    const alertText = document.getElementById('alertText');
    const alertBtn = document.getElementById('alertBtn');

    const editModal = document.getElementById('editModal');

    function showAlert(msg) {
      alertText.textContent = msg;
      alertModal.classList.add('show');
    }
    alertBtn.addEventListener('click', () => alertModal.classList.remove('show'));
    alertModal.addEventListener('click', (e) => {
      if (e.target.getAttribute('data-close') === 'true') alertModal.classList.remove('show');
    });

    prevPageBtn.addEventListener('click', () => {
      if (currentPage > 1) {
        currentPage--;
        renderRows();
      }
    });

    nextPageBtn.addEventListener('click', () => {
      const maxPage = Math.ceil(allData.length / pageSize);
      if (currentPage < maxPage) {
        currentPage++;
        renderRows();
      }
    });

    function renderRows() {
      resultBody.innerHTML = '';
      if (!allData || allData.length === 0) {
        statusText.textContent = '加载中...';
        paginationContainer.style.display = 'none';
        return;
      }

      const maxPage = Math.ceil(allData.length / pageSize);
      if (currentPage > maxPage) currentPage = maxPage;
      if (currentPage < 1) currentPage = 1;

      const startIndex = (currentPage - 1) * pageSize;
      const endIndex = Math.min(startIndex + pageSize, allData.length);
      const currentData = allData.slice(startIndex, endIndex);
      const allowEdit = canEdit(currentRole);

      statusText.textContent = '';
      currentData.forEach(item => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td>${item.stuId || ''}</td>
          <td>${item.name || ''}</td>
          <td>${item.account || ''}</td>
          <td>${item.gender || ''}</td>
          <td>${item.hobby || ''}</td>
          <td>${item.phone || ''}</td>
          <td>${item.securityQuestion || ''}</td>
          <td class="col-action">${allowEdit ? `<button class="ui-btn" style="padding: 4px 10px; font-size:12px; border-radius:6px; background:var(--primary); cursor:pointer;" data-account="${item.account}" data-gender="${item.gender}" data-hobby="${item.hobby}" data-phone="${item.phone}" data-seq="${item.securityQuestion}" data-seqans="${item.securityAnswer}" data-pwd="${item.password}">编辑</button>` : ''}</td>
        `;
        resultBody.appendChild(tr);
      });

      paginationContainer.style.display = 'flex';
      pageInfoSpan.textContent = `${currentPage} / ${maxPage}`;
      prevPageBtn.disabled = currentPage === 1;
      nextPageBtn.disabled = currentPage === maxPage;
      prevPageBtn.style.opacity = currentPage === 1 ? '0.5' : '1';
      nextPageBtn.style.opacity = currentPage === maxPage ? '0.5' : '1';
    }

    // ?0?0?1?7登录?1?7?0?7?1?7?保存2?9教师总数 5?2课程名称
    document.getElementById('resultBody').addEventListener('click', function(e) {
      const btn = e.target.closest('.ui-btn[data-account]');
      if (!btn || !canEdit(currentRole)) return;
      openEdit(
        btn.getAttribute('data-account') || '',
        btn.getAttribute('data-gender') || '',
        btn.getAttribute('data-hobby') || '',
        btn.getAttribute('data-phone') || '',
        btn.getAttribute('data-seq') || '',
        btn.getAttribute('data-seqans') || '',
        btn.getAttribute('data-pwd') || ''
      );
    });

    function applyRolePermissions(role) {
      currentRole = (role || 'student').toLowerCase();
      document.body.classList.toggle('hide-action', !canEdit(currentRole));
      if (!canExportImport(currentRole)) {
        const exportBtn = document.getElementById('exportExcelBtn');
        const importBtn = document.getElementById('importExcelBtn');
        if (exportBtn) exportBtn.style.display = 'none';
        if (importBtn) importBtn.style.display = 'none';
      }
    }

    function canManage(role) {
      return role === 'admin' || role === 'teacher';
    }

    function canEdit(role) {
      return role === 'admin';
    }

    function canExportImport(role) {
      return role === 'admin';
    }

    fetch(basePath + '/checkLogin', { credentials: 'same-origin' })
            .then(res => res.json())
            .then(data => {
              if (!data.loggedIn) {
                window.location.href = basePath + '/login.jsp';
              } else {
                applyRolePermissions(data.role || 'student');
                if (!canManage(currentRole)) {
                  showAlert('你没有管理学生的权限');
                  setTimeout(function() {
                    window.location.href = basePath + '/index.jsp';
                  }, 1200);
                  return;
                }

                fetchStudents();
              }
            })
            .catch(() => {
              window.location.href = basePath + '/login.jsp';
            });

    function fetchStudents() {
      statusText.textContent = '搜索中...';
      const keyword = document.getElementById('keywordInput').value.trim();
      const gender = document.getElementById('genderFilter').value;
      const params = new URLSearchParams();
      if (keyword) params.append('keyword', keyword);
      if (gender) params.append('gender', gender);

      fetch(basePath + '/studentSearch' + (params.toString() ? '?' + params.toString() : ''), { credentials: 'same-origin' })
              .then(res => res.json())
              .then(data => {
                if (!data.success) {
                  statusText.textContent = data.message || '查询完成';
                  allData = [];
                  renderRows();
                  return;
                }
                allData = data.data || [];
                currentPage = 1;
                renderRows();
              })
              .catch(err => {
                console.error(err);
                statusText.textContent = '查询失败';
                allData = [];
                renderRows();
              });
    }

    function openEdit(account, gender, hobby, phone, seqQ, seqA, psw) {
      if (!canEdit(currentRole)) {
        showAlert('你没有编辑权限');
        return;
      }
      currentEditStudent = {
        account: account || '',
        gender: gender || '',
        hobby: hobby || '',
        phone: phone || '',
        securityQuestion: seqQ || '',
        securityAnswer: seqA || '',
        password: psw || ''
      };
      document.getElementById('editAccount').value = currentEditStudent.account;
      const select = document.getElementById('editFieldSelect');
      select.value = 'gender';
      document.getElementById('editFieldValue').value = currentEditStudent.gender;
      editModal.classList.add('show');
    }
    window.openEdit = openEdit;

    document.getElementById('editFieldSelect').addEventListener('change', function() {
      document.getElementById('editFieldValue').value = currentEditStudent[this.value] || '';
    });

    document.getElementById('cancelEditBtn').addEventListener('click', () => editModal.classList.remove('show'));
    editModal.addEventListener('click', (e) => {
      if (e.target.getAttribute('data-close') === 'true') editModal.classList.remove('show');
    });

    document.getElementById('saveEditBtn').addEventListener('click', () => {
      const field = document.getElementById('editFieldSelect').value;
      const value = document.getElementById('editFieldValue').value.trim();
      const account = document.getElementById('editAccount').value;

      if (!value) {
        showAlert('请选择要修改的字段');
        return;
      }

      const params = new URLSearchParams();
      params.append('account', account);
      params.append(field, value);

      fetch(basePath + '/updateStudent', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        credentials: 'same-origin',
        body: params
      })
              .then(res => res.json())
              .then(data => {
                editModal.classList.remove('show');
                if (data.success) {
                    showAlert('保存成功');
                } else {
                  showAlert(data.message || '修改失败');
                }
              })
              .catch(err => {
                console.warn(err);
                editModal.classList.remove('show');
                showAlert('保存失败，请重试');
              });
    });

    document.getElementById('searchBtn').addEventListener('click', function() {
      fetchStudents();
    });
    document.getElementById('resetBtn').addEventListener('click', function() {
      document.getElementById('keywordInput').value = '';
      document.getElementById('genderFilter').value = '';
      currentPage=1; fetchStudents();
    });
  })();
</script>
</body>
</html>
