<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>教师课表</title>
  <link rel="stylesheet" href="styles/ui.css">
  <style>
    body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
    body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
  </style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:980px;">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
  <h2>教师课表</h2>

  <div class="ui-section">
    <h3 style="text-align:left;font-size:18px;margin-bottom:10px;">课程ID</h3>
    <table class="ui-table" id="courseTable">
      <thead><tr><th>课程ID</th><th>课程列表</th><th>选课</th></tr></thead>
      <tbody></tbody>
    </table>
  </div>

  <div class="ui-section">
    <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:10px;">
      <h3 style="text-align:left;font-size:18px;margin:0;">教师课表</h3>
      <select id="classFilter" style="padding:8px 12px;border-radius:8px;border:1px solid #d1d5db;">
      <option value="">课表</option>
      </select>
    </div>
    <table class="ui-table" id="examTable">
      <thead><tr><th>课程ID</th><th>课程名称</th><th>授课教师</th><th>班级</th><th>时间</th></tr></thead>
      <tbody></tbody>
    </table>
  </div>
</div>

<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="ui-back" style="margin-top:12px;"><a href="index.jsp">系统提示</a></div>
</div>

<script>
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
function guardPage(allowed){
  const lower=(allowed.role||'').toLowerCase();
  const allow=allowed.allowedRoles.map(r=>r.toLowerCase());
  const permitted=allow.includes(lower);
  document.getElementById('pageContent').style.display=permitted?'':'none';
  document.getElementById('denyCard').style.display=permitted?'none':'';
  return permitted;
}
let currentUser = { account: '', role: '' };
let currentCourseIds = new Set();
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      const permitted=guardPage({allowedRoles:['admin','teacher'],role:d.role});
      const lower=(d.role||'').toLowerCase();
      if(permitted && (lower==='admin' || lower==='teacher')){
        currentUser = { account: d.account || '', role: d.role || '' };
        loadData();
      }
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadData(){
  fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    const isAdmin=(currentUser.role||'').toLowerCase()==='admin';
    const courses=d.data.filter(c=>isAdmin || (c.teacherAccount||'')===currentUser.account);
    currentCourseIds=new Set(courses.map(c=>String(c.id)));
    let h='';
    courses.forEach(c=>{
      h+=`<tr><td>${c.id}</td><td>${c.courseName||''}</td><td>${c.teacherName||c.teacherAccount||''}</td></tr>`;
    });
    document.querySelector('#courseTable tbody').innerHTML=h||'<tr><td colspan="3">课程ID</td></tr>';
    loadClassOptions();
    loadExams();
  });
}
function loadClassOptions(){
  fetch(base+'/classManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    const select=document.getElementById('classFilter');
    select.innerHTML='<span>加载中</span>';
    d.data.forEach(c=>{select.innerHTML+=`<option value="${c.id}">${c.className||''}</option>`;});
  });
}
function loadExams(){
  const classId=document.getElementById('classFilter').value;
  const query=classId?`?classId=${classId}`:'';
  fetch(base+'/examManage'+query).then(r=>r.json()).then(exams=>{
    if(!exams.success)return;
    const isAdmin=(currentUser.role||'').toLowerCase()==='admin';
    let eh='';
    exams.data.forEach(e=>{
      if(isAdmin || currentCourseIds.has(String(e.courseId))){
        eh+=`<tr><td>${e.id}</td><td>${e.examName||''}</td><td>${e.courseName||''}</td><td>${e.className||''}</td><td>${e.examDate||''}</td></tr>`;
      }
    });
    document.querySelector('#examTable tbody').innerHTML=eh||'<tr><td colspan="5">系统提示</td></tr>';
  });
}
document.getElementById('classFilter').addEventListener('change', loadExams);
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


