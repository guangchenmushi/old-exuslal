<title>课程表</title><%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>班级</title>
  <link rel="stylesheet" href="styles/ui.css">
  <style>
    body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
    body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
    .section-title{text-align:left;font-size:18px;margin:16px 0 10px;padding-bottom:6px;border-bottom:2px solid var(--brand);color:var(--text);}
  </style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:1020px;">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
  <h2>课程表</h2>
  <div style="display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:12px;">
    <span style="color:#6b7280;">课程表</span>
    <select id="classFilter" style="padding:8px 12px;border-radius:8px;border:1px solid #d1d5db;">
      <option value="">课表</option>
    </select>
  </div>

  <h3 class="section-title">班级课表</h3>
  <table class="ui-table" id="classCourseTable">
    <thead><tr><th>班级</th><th>课程</th><th>教师</th><th>课程时间</th></tr></thead>
    <tbody><tr><td colspan="4">暂无数据</td></tr></tbody>
  </table>

  <h3 class="section-title" id="scheduleTitle">考试安排</h3>
  <table class="ui-table" id="scheduleTable" style="display:none;">
    <thead><tr><th>考试名称</th><th>课程名称</th><th>班级</th><th>考试日期</th></tr></thead>
    <tbody><tr><td colspan="4">暂无数据</td></tr></tbody>
  </table>

  <h3 class="section-title">我的课程</h3>
  <table class="ui-table" id="courseTable">
    <thead><tr><th>课程名称</th><th>任课教师</th><th>上课时间</th></tr></thead>
    <tbody><tr><td colspan="3">暂无数据</td></tr></tbody>
  </table>
</div>

<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>

<script>
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
let currentClassId='';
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
      const permitted=guardPage({allowedRoles:['admin','student','teacher'],role:d.role});
      if(permitted){
        currentClassId=d.classId!=null?String(d.classId):'';
        const role=(d.role||'').toLowerCase();
        // 学生看不到考试安排
        if(role==='student'){
          document.getElementById('scheduleTitle').style.display='none';
          document.getElementById('scheduleTable').style.display='none';
        } else {
          document.getElementById('scheduleTitle').style.display='';
          document.getElementById('scheduleTable').style.display='';
        }
        // 先加载班级下拉框，再加载课程数据
        loadClassOptions().then(() => {
          loadClassCourses();
          loadSchedule();
        });
        if(role==='student' || role==='admin'){
          loadSelectedCourses();
        } else {
          document.querySelector('#courseTable tbody').innerHTML='<tr><td colspan="3">暂无数据</td></tr>';
        }
      }
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadClassCourses(){
  const classId=document.getElementById('classFilter').value;
  const params=classId?`?classId=${classId}`:'';
  fetch(base+'/classCourse'+params).then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(cc=>{
      h+=`<tr><td>${cc.className||''}</td><td>${cc.courseName||''}</td><td>${cc.teacherName||cc.teacherAccount||''}</td><td>${cc.scheduleTime||''}</td></tr>`;
    });
    document.querySelector('#classCourseTable tbody').innerHTML=h||'<tr><td colspan="4">加载中...</td></tr>';
  });
}
function loadSelectedCourses(){
  fetch(base+'/courseSelection').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(c=>{
      h+=`<tr><td>${c.courseName||''}</td><td>${c.teacherName||c.teacherAccount||''}</td><td>${c.scheduleTime||''}</td></tr>`;
    });
    document.querySelector('#courseTable tbody').innerHTML=h||'<tr><td colspan="3">暂无数据</td></tr>';
  });
}
function loadClassOptions(){
  return fetch(base+'/classManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    const select=document.getElementById('classFilter');
    select.innerHTML='<option value="">课表</option>';
    d.data.forEach(c=>{select.innerHTML+=`<option value="${c.id}">${c.className||''}</option>`;});
    if(currentClassId){select.value=currentClassId;}
  });
}
function loadSchedule(){
  const classId=document.getElementById('classFilter').value;
  const query=classId?`?classId=${classId}`:'';
  fetch(base+'/examManage'+query).then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(e=>{
      h+=`<tr><td>${e.examName||''}</td><td>${e.courseName||''}</td><td>${e.className||''}</td><td>${e.examDate||''}</td></tr>`;
    });
    document.querySelector('#scheduleTable tbody').innerHTML=h||'<tr><td colspan="4">系统提示</td></tr>';
  });
}
document.getElementById('classFilter').addEventListener('change', function(){
  loadClassCourses();
  loadSchedule();
});
checkLogin();
</script>
<script>
  (function() {
    function setRandomBg() {
      const images = ['12.jpg', '14.jpg', '15.jpg', '16.jpg', '17.jpg', '18.jpg'];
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


