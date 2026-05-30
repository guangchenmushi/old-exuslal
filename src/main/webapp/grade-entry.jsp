<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>录入成绩</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.ui-bar{display:flex;gap:10px;flex-wrap:wrap;margin-bottom:12px;}</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:850px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>录入成绩</h2>

<h3>单个录入</h3>
<div class="ui-bar">
  <select id="examSelect" style="flex:2;"><option value="">选择</option></select>
  <input id="studentAccount" placeholder="学号/账号" style="flex:1;">
  <input id="score" type="number" step="0.5" placeholder="成绩" style="flex:1;">
  <button class="ui-btn" type="button" onclick="enterGrade()" style="background:#2563eb;width:auto;">确认</button>
</div>

<h3 style="margin-top:16px;">批量导入</h3>
<div class="ui-bar">
  <select id="batchExamSelect" style="flex:2;"><option value="">选择</option></select>
  <input type="file" id="fileInput" accept=".xlsx,.xls" style="display:none;">
  <button class="ui-btn" type="button" onclick="document.getElementById('fileInput').click()" style="background:#059669;width:auto;">导入Excel</button>
  <span id="uploadStatus" style="color:#6b7280;align-self:center;"></span>
</div>
<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>
</div>
<div class="toast-modal" id="toast"><div class="toast-card"><h3 id="toastTitle">系统提示</h3><p id="toastMsg"></p><button onclick="document.getElementById('toast').classList.remove('show')">知道了</button></div></div>
<script>function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}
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
  return permitted;
}
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      applyRolePermissions(d.role);
      const permitted=guardPage({allowedRoles:['admin','teacher'],role:d.role});
      if(permitted){loadExams();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadExams(){
  fetch(base+'/examManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let o='';
    d.data.forEach(e=>{o+=`<option value="${e.id}">${e.examName||''} (${e.className||''})</option>`;});
    document.getElementById('examSelect').innerHTML='<option value="">选择</option>'+o;
    document.getElementById('batchExamSelect').innerHTML='<option value="">选择</option>'+o;
  });
}
function enterGrade(){
  const p=new URLSearchParams();
  p.append('examId',document.getElementById('examSelect').value);
  p.append('studentAccount',document.getElementById('studentAccount').value);
  p.append('score',document.getElementById('score').value);
  fetch(base+'/gradeEntry',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>{toast(d.success?'成功':'失败', d.message);if(d.success){document.getElementById('studentAccount').value='';document.getElementById('score').value='';}});
}
document.getElementById('fileInput').addEventListener('change',function(){
  if(!this.files.length)return;
  const examId=document.getElementById('batchExamSelect').value;
  if(!examId){toast('提示', '请先选择考试');return;}
  const fd=new FormData();fd.append('examId',examId);fd.append('file',this.files[0]);
  document.getElementById('uploadStatus').textContent='导入中...';
  fetch(base+'/gradeEntry',{method:'PUT',body:fd}).then(r=>r.json()).then(d=>{toast(d.success?'成功':'失败', d.message);document.getElementById('uploadStatus').textContent='';this.value='';});
});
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

