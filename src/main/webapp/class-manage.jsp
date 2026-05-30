<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>班级管理</title>
<link rel="stylesheet" href="styles/ui.css">
<style>
body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.class-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(240px,1fr));gap:16px;margin-top:12px;}
.class-card{background:rgba(255,255,255,0.85);backdrop-filter:blur(8px);border-radius:14px;padding:16px;cursor:pointer;border:1px solid #e5e7eb;transition:all .2s;}
.class-card:hover{box-shadow:0 8px 24px rgba(0,0,0,.12);transform:translateY(-2px);}
.class-card h3{margin:0 0 6px;color:var(--brand);}
.class-card p{margin:2px 0;color:#6b7280;font-size:14px;}
#studentModal,.toast-modal{display:none;position:fixed;inset:0;z-index:1000;background:rgba(0,0,0,.4);justify-content:center;align-items:center;}
#studentModal.show,.toast-modal.show{display:flex;}
.modal-content,.toast-card{background:#fff;border-radius:14px;padding:24px;max-width:700px;width:90%;max-height:80vh;overflow-y:auto;}
.toast-card{max-width:380px;text-align:center;}
.toast-card h3{margin:0 0 10px;font-size:18px;}
.toast-card p{color:#6b7280;margin-bottom:16px;line-height:1.6;}
.toast-card button{width:100%;padding:10px;border-radius:10px;background:#2563eb;color:#fff;border:none;cursor:pointer;font-weight:bold;font-size:15px;}
</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:960px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>班级管理</h2>
<div style="display:flex;gap:10px;flex-wrap:wrap;margin-bottom:14px;">
  <input id="className" placeholder="班级名称" style="flex:2;padding:10px;border-radius:8px;border:1px solid #ccc;">
  <input id="grade" placeholder="年级" style="flex:1;padding:10px;border-radius:8px;border:1px solid #ccc;">
  <input id="major" placeholder="专业" style="flex:1;padding:10px;border-radius:8px;border:1px solid #ccc;">
  <button class="ui-btn" type="button" onclick="addClass()" data-role="teacher" style="width:auto;">创建班级</button>
</div>
<div class="class-grid" id="classGrid"></div>
</div>

<div id="studentModal"><div class="modal-content">
  <h3 id="modalTitle"></h3>
  <div class="transfer-bar">
    <input id="transferStuId" placeholder="输入学生账号转班">
    <button type="button" class="ui-btn" onclick="transferStudent()" style="width:auto;">转入</button>
    <button type="button" class="ui-btn ui-btn--ghost" onclick="closeModal()" style="width:auto;">关闭</button>
  </div>
  <table class="ui-table"><thead><tr><th>学号</th><th>姓名</th><th>性别</th><th>电话</th></tr></thead><tbody id="studentBody"></tbody></table>
</div></div>
<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>
<div class="toast-modal" id="toast"><div class="toast-card">
  <h3 id="toastTitle">系统提示</h3><p id="toastMsg"></p>
  <button onclick="document.getElementById('toast').classList.remove('show')">知道了</button>
</div></div>
<script>function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}</script>

<script>
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
let currentClassId=null;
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
  return permitted;
}
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      applyRolePermissions(d.role);
      const permitted=guardPage({allowedRoles:['admin','teacher'],role:d.role});
      if(permitted){loadClasses();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadClasses(){
  fetch(base+'/classManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(c=>{
      h+=`<div class="class-card" onclick="openClass(${c.id},'${(c.className||'').replace(/'/g,"\\'")}')">
        <h3>${c.className||''}</h3>
        <p>年级: ${c.grade||''}</p>
        <p>专业: ${c.major||''}</p>
      </div>`;
    });
    document.getElementById('classGrid').innerHTML=h;
  });
}
function addClass(){
  const p=new URLSearchParams();
  p.append('className',document.getElementById('className').value);
  p.append('grade',document.getElementById('grade').value);
  p.append('major',document.getElementById('major').value);
  fetch(base+'/classManage',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>{toast(d.success?'?1?7?0?6?1?7':'系统提示',d.message||'');if(d.success)loadClasses();});
}
function openClass(id,name){
  currentClassId=id;
  document.getElementById('modalTitle').textContent=name;
  document.getElementById('studentModal').classList.add('show');
  fetch(base+'/listStudents?classId='+id).then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(u=>{
      h+=`<tr><td>${u.stu_id||''}</td><td>${u.name||''}</td><td>${u.gender||''}</td><td>${u.phone||''}</td></tr>`;
    });
    document.getElementById('studentBody').innerHTML=h||'<tr><td colspan="4">密码学号</td></tr>';
  });
}
function transferStudent(){
  const stuId=document.getElementById('transferStuId').value.trim();
  if(!stuId){toast('提示','操作失败');return;}
  fetch(base+'/assignClass',{method:'PUT',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:'account='+stuId+'&classId='+currentClassId})
    .then(r=>r.json()).then(d=>{toast(d.success?'班级?1?7?0?6?1?7':'班级?0?2·',d.message);if(d.success)openClass(currentClassId,document.getElementById('modalTitle').textContent);});
}
function closeModal(){document.getElementById('studentModal').classList.remove('show');}
document.getElementById('studentModal').addEventListener('click',function(e){if(e.target===this)closeModal();});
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

