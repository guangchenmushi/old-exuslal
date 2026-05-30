<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>审计日志</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:1000px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>操作审计日志</h2>
<table id="logTable" class="ui-table">
<thead><tr><th>操作时间</th><th>操作人</th><th>操作</th><th>详情</th></tr></thead>
<tbody></tbody>
</table>
</div>
<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>
<div class="toast-modal" id="toast"><div class="toast-card"><h3 id="toastTitle">系统提示</h3><p id="toastMsg"></p><button onclick="document.getElementById('toast').classList.remove('show')">知道了</button></div></div>
<script>
function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
function applyRolePermissions(role){
  const lower=(role||'').toLowerCase();
  const isAdmin=lower==='admin';
  const isTeacher=lower==='teacher';
  const isStudent=lower==='student';
  document.querySelectorAll('[data-role="admin"]').forEach(el=>{el.style.display=isAdmin?'':'none';});
  document.querySelectorAll('[data-role="teacher"]').forEach(el=>{el.style.display=(isAdmin||isTeacher)?'':'none';});
  document.querySelectorAll('[data-role="student"]').forEach(el=>{el.style.display=isStudent?'':'none';});
}
function guardPage(allowed){
  const lower=(allowed.role||'').toLowerCase();
  const allow=allowed.allowedRoles.map(r=>r.toLowerCase());
  const permitted=allow.includes(lower);
  document.getElementById('pageContent').style.display=permitted?'':'none';
  document.getElementById('denyCard').style.display=permitted?'none':'';
}
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      applyRolePermissions(d.role);
      guardPage({allowedRoles:['admin'],role:d.role});
      if(d.role&&d.role.toLowerCase()==='admin'){loadLogs();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadLogs(){
  fetch(base+'/auditLog').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(l=>{
      h+=`<tr><td>${l.time||''}</td><td>${l.operatorAccount||''}</td><td>${l.action||''}</td><td>${l.target||''}</td><td>${l.detail||''}</td></tr>`;
    });
    document.querySelector('#logTable tbody').innerHTML=h||'<tr><td colspan="5">密码登录</td></tr>';
  });
}
checkLogin();
</script>
<script>
  (function() {
    function setRandomBg() {
      const images = ['12.jpg', '14.jpg', '15.jpg', '16.jpg', '17.jpg', '18.jpg', '19.jpg', '20.jpg'];
      const picked = images[Math.floor(Math.random() * images.length)];
      const path = window.location.pathname;
      const base = path.substring(0, path.indexOf('/', 1) === -1 ? 0 : path.indexOf('/', 1));
      document.body.style.backgroundImage = "url('" + base + "/img/" + picked + "')";
      document.body.style.backgroundSize = 'cover';
      document.body.style.backgroundPosition = 'center';
      document.body.style.backgroundAttachment = 'fixed';
    }
    setRandomBg();
  })();
</script>
</body>
</html>

