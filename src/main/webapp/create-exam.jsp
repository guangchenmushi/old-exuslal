<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>创建考试</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>创建考试</h2>

<div class="ui-bar">
  <input id="examName" placeholder="" style="flex:2;">
  <select id="courseSelect" style="flex:1;"><option value="">创建考试</option></select>
  <select id="classSelect" style="flex:1;"><option value="">班级</option></select>
  <input id="examDate" type="date" style="flex:1;">
  <button class="ui-btn" type="button" onclick="createExam()" style="width:auto;">确认</button>
</div>

<h3 style="margin:14px 0 8px;">考试管理</h3>
<table id="examTable" class="ui-table">
<thead><tr><th>ID</th><th></th><th>创建考试</th><th>班级</th><th>密码</th></tr></thead>
<tbody></tbody>
</table>
</div>
<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:var(--text-secondary);line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>

<script>function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
function applyRolePermissions(role){
  const lower=(role||'').toLowerCase();
  document.querySelectorAll('[data-role="admin"]').forEach(el=>{el.style.display=lower==='admin'?'':'none';});
  document.querySelectorAll('[data-role="teacher"]').forEach(el=>{el.style.display=(lower==='admin'||lower==='teacher')?'':'none';});
  document.querySelectorAll('[data-role="student"]').forEach(el=>{el.style.display=lower==='student'?'':'none';});
}
function guardPage(allowed){
  const lower=(allowed.role||'').toLowerCase();
  const permit=allowed.allowedRoles.map(r=>r.toLowerCase()).includes(lower);
  document.getElementById('pageContent').style.display=permit?'':'none';
  document.getElementById('denyCard').style.display=permit?'none':'';
  return permit;
}
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      applyRolePermissions(d.role);
      if(guardPage({allowedRoles:['admin','teacher'],role:d.role})){load();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function load(){
  fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
    if(d.success)d.data.forEach(c=>{
      document.getElementById('courseSelect').innerHTML+=`<option value="${c.id}">${c.courseName||''}</option>`;
    });
  });
  fetch(base+'/classManage').then(r=>r.json()).then(d=>{
    if(d.success)d.data.forEach(c=>{
      document.getElementById('classSelect').innerHTML+=`<option value="${c.id}">${c.className||''}</option>`;
    });
  });
  loadExams();
}
function loadExams(){
  fetch(base+'/examManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(e=>{
      h+=`<tr><td>${e.id}</td><td>${e.examName||''}</td><td>${e.courseName||''}</td><td>${e.className||''}</td><td>${e.examDate||''}</td></tr>`;
    });
    document.querySelector('#examTable tbody').innerHTML=h;
  });
}
function createExam(){
  const p=new URLSearchParams();
  p.append('examName',document.getElementById('examName').value);
  p.append('courseId',document.getElementById('courseSelect').value);
  p.append('classId',document.getElementById('classSelect').value);
  p.append('examDate',document.getElementById('examDate').value);
  fetch(base+'/examManage',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>{toast(d.success?'保存1?7?0?6?1?7':'保存0?2·',d.message);if(d.success){loadExams();document.getElementById('examName').value='';}});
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
    }
    setRandomBg();
  })();
</script>
</body>
</html>

