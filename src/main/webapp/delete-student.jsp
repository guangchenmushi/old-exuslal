<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>删除学生</title>
    <link rel="stylesheet" href="styles/ui.css">
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page page-delete">
<div class="ui-card ui-wide ui-fade-in">
    <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
    <h2>删除学生</h2>
    <div class="ui-toolbar">
        <input type="text" id="searchInput" placeholder="搜索姓名/学号">
        <button id="searchBtn">搜索</button>
        <button id="resetBtn" class="ui-btn--ghost">重置</button>
    </div>
    <div id="tableContainer" class="ui-scroll">
        <div class="ui-pill">暂无数据</div>
    </div>
    <div id="pagination" class="ui-pagination" style="display: none;">
        <button id="prevPage" class="ui-btn--ghost" style="padding: 4px 10px; width: auto; border-radius: 6px; font-size: 13px;">上一页</button>
        <span id="pageInfo" class="page-info">1 / 1</span>
        <button id="nextPage" class="ui-btn--ghost" style="padding: 4px 10px; width: auto; border-radius: 6px; font-size: 13px;">下一页</button>
    </div>
</div>

<div class="ui-modal" id="customModal" aria-hidden="true">
    <div class="ui-modal-overlay" data-close="true"></div>
    <div class="ui-modal-card" role="dialog" aria-modal="true">
        <div class="ui-modal-title" id="customModalTitle">系统提示</div>
        <div class="ui-modal-text" id="customModalText">确定要删除该学生吗？</div>
        <div style="display: flex; gap: 10px; justify-content: center;">
            <button type="button" class="ui-modal-btn" id="customModalConfirmBtn">确认删除</button>
            <button type="button" class="ui-modal-btn" id="customModalCancelBtn" style="background: #e5e7eb; color: #374151; display: none;">取消</button>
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

        function setRandomBackground() {
            const images = ['12.jpg', '14.jpg', '15.jpg', '16.jpg', '17.jpg', '18.jpg', '19.jpg', '20.jpg'];
            const picked = images[Math.floor(Math.random() * images.length)];
            document.body.style.backgroundImage = `url('${basePath}/img/${picked}')`;
        }

        setRandomBackground();

        const customModal = document.getElementById('customModal');
        const modalTitle = document.getElementById('customModalTitle');
        const modalText = document.getElementById('customModalText');
        const confirmBtn = document.getElementById('customModalConfirmBtn');
        const cancelBtn = document.getElementById('customModalCancelBtn');
        let confirmAction = null;

        let allStudents = [];
        let currentPage = 1;
        const pageSize = 15;

        const prevPageBtn = document.getElementById('prevPage');
        const nextPageBtn = document.getElementById('nextPage');
        const pageInfoSpan = document.getElementById('pageInfo');
        const paginationContainer = document.getElementById('pagination');

        function showModal(title, text, type = 'info', onConfirm = null) {
            modalTitle.textContent = title;
            modalText.textContent = text;
            confirmAction = onConfirm;
            if (type === 'confirm') {
                cancelBtn.style.display = 'inline-block';
                confirmBtn.style.background = '#ef4444';
                confirmBtn.textContent = '确认删除';
                cancelBtn.textContent = '';
            } else {
                cancelBtn.style.display = 'none';
                confirmBtn.style.background = 'var(--primary)';
                confirmBtn.textContent = '确认';
            }
            customModal.style.display = 'flex';
        }

        function closeModal() {
            customModal.style.display = 'none';
            confirmAction = null;
        }

        confirmBtn.addEventListener('click', () => {
            if (confirmAction) confirmAction();
            if (cancelBtn.style.display === 'none') closeModal();
        });

        cancelBtn.addEventListener('click', closeModal);
        customModal.addEventListener('click', (e) => {
            if (e.target.getAttribute('data-close') === 'true') closeModal();
        });

        prevPageBtn.addEventListener('click', () => {
            if (currentPage > 1) {
                currentPage--;
                renderTable();
            }
        });

        nextPageBtn.addEventListener('click', () => {
            const maxPage = Math.ceil(allStudents.length / pageSize);
            if (currentPage < maxPage) {
                currentPage++;
                renderTable();
            }
        });

        fetch(basePath + '/checkLogin', { credentials: 'same-origin' })
            .then(res => res.json())
            .then(data => {
                if (!data.loggedIn) {
                    window.location.href = basePath + '/login.jsp';
                    return;
                }
                const role = (data.role || '').toLowerCase();
                if (role !== 'admin') {
                    showModal('提示', '你没有删除权限');
                    setTimeout(() => {
                        window.location.href = basePath + '/index.jsp';
                    }, 1200);
                } else {
                    loadStudents();
                }
            });

        function renderTable() {
            const container = document.getElementById('tableContainer');
            if (!allStudents || allStudents.length === 0) {
                container.innerHTML='<span>加载中</span>';
                paginationContainer.style.display = 'none';
                return;
            }

            const maxPage = Math.ceil(allStudents.length / pageSize);
            if (currentPage > maxPage) currentPage = maxPage;
            if (currentPage < 1) currentPage = 1;

            const startIndex = (currentPage - 1) * pageSize;
            const endIndex = Math.min(startIndex + pageSize, allStudents.length);
            const currentData = allStudents.slice(startIndex, endIndex);

            let html = '<table class="ui-table"><thead><tr><th>学号</th><th>姓名</th><th>账号</th><th>性别</th><th>操作</th></tr></thead><tbody>';
            currentData.forEach(s => {
                html += `<tr>
                    <td>${s.stu_id || ''}</td>
                    <td>${s.name || ''}</td>
                    <td>${s.account || ''}</td>
                    <td>${s.gender || ''}</td>
                    <td><button class="ui-btn ui-btn--danger" data-account="${s.account}" style="padding: 4px 10px; border-radius: 6px; font-size: 13px;">删除</button></td>
                </tr>`;
            });
            html += '</tbody></table>';
            container.innerHTML = html;

            paginationContainer.style.display = 'flex';
            pageInfoSpan.textContent = `${currentPage} / ${maxPage}`;
            prevPageBtn.disabled = currentPage === 1;
            nextPageBtn.disabled = currentPage === maxPage;
            prevPageBtn.style.opacity = currentPage === 1 ? '0.5' : '1';
            nextPageBtn.style.opacity = currentPage === maxPage ? '0.5' : '1';

            document.querySelectorAll('.ui-btn[data-account]').forEach(btn => {
                btn.addEventListener('click', function() {
                    const account = this.getAttribute('data-account');
                    showModal('确认删除', `确定要删除学生 ${account} 吗？`, 'confirm', () => {
                        closeModal();
                        deleteStudent(account);
                    });
                });
            });
        }

        function loadStudents(keyword = '') {
            try {
                const container = document.getElementById('tableContainer');
                container.innerHTML = '<div class="ui-pill">暂无数据</div>';
                let url = basePath + '/listStudents';
                if (keyword) {
                    url += '?keyword=' + encodeURIComponent(keyword);
                }
                fetch(url, { credentials: 'same-origin' })
                    .then(res => res.json())
                    .then(data => {
                        if (data.success) {
                            allStudents = data.data || [];
                            currentPage = 1;
                            renderTable();
                        } else {
                            container.innerHTML='<span>暂无数据</span>';
                        }
                    })
                    .catch(err => {
                        console.error(err);
                        container.innerHTML='<span>加载中</span>';
                    });
            } catch (e) {
                console.error('Error', e);
                const container = document.getElementById('tableContainer');
                container.innerHTML='<span>加载中</span>';
            }
        }

        function deleteStudent(account) {
            try {
                const formData = new URLSearchParams();
                formData.append('account', account);
                fetch(basePath + '/deleteStudent', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    credentials: 'same-origin',
                    body: formData
                })
                    .then(res => res.json())
                    .then(data => {
                        if (data.success) {
                            showModal('系统提示', '删除成功');
                            loadStudents(document.getElementById('searchInput').value.trim());
                        } else {
                            showModal('系统提示', '删除失败: ' + data.message);
                        }
                    })
                    .catch(err => {
                        console.error(err);
                        showModal('提示','操作失败');
                    });
            } catch (e) {
                console.error('Error', e);
                showModal('系统提示', '操作失败: ' + e.message);
            }
        }

        document.getElementById('searchBtn').addEventListener('click', () => {
            loadStudents(document.getElementById('searchInput').value.trim());
        });
        document.getElementById('resetBtn').addEventListener('click', () => {
            document.getElementById('searchInput').value = '';
            loadStudents();
        });

        loadStudents();
    })();
</script>
</body>
</html>
