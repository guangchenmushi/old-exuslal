<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>考试管理</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.ui-bar{display:flex;gap:10px;flex-wrap:wrap;margin-bottom:15px;}.ui-bar input,.ui-bar select{padding:10px;border-radius:8px;border:1px solid var(--border);}.ui-bar button{padding:10px 20px;border-radius:8px;color:#fff;border:none;cursor:pointer;font-weight:bold;}</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" style="max-width:1000px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>考试与成绩管理</h2>

<h3></h3>
<div class="ui-bar">
  <input id="examName" placeholder="考试名称" style="flex:2;">
  <select id="courseSelect" style="flex:1;"><option value="">请选择课程</option></select>
  <select id="classSelect" style="flex:1;"><option value="">请选择班级</option></select>
  <input id="examDate" type="date" style="flex:1;">
  <button class="ui-btn" onclick="createExam()" style="width:auto;">确认</button>
</div>

<h3>考试名称</h3>
<table id="examTable" class="ui-table">
<thead><tr><th>ID</th><th>考试名称</th><th>课程</th><th>班级</th><th>日期</th><th>操作</th></tr></thead>
<tbody></tbody>
</table>

<h3 style="margin-top:25px;">创建考试</h3>
<div class="ui-bar">
  <select id="gradeExamSelect" style="flex:1;"><option value="">选择</option></select>
  <input id="studentAccount" placeholder="学号/账号" style="flex:1;">
  <input id="score" placeholder="成绩" type="number" step="0.5" style="flex:1;">
  <button class="ui-btn" onclick="enterGrade()" style="width:auto;">确认</button>
</div>

<h3>发布成绩</h3>
<div class="ui-bar">
  <select id="queryExamSelect" style="flex:1;"><option value="">选择</option></select>
  <button class="ui-btn" onclick="queryGrades()" style="width:auto;">成绩</button>
  <button class="ui-btn--primary" onclick="queryRanking()" style="width:auto;">确认</button>
</div>
<div id="gradeResult" style="margin-top:10px;"></div>
<div id="statsResult" style="margin-top:5px;font-weight:bold;"></div>
</div>

<script>
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();

function loadData(){
  fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
    if(d.success) d.data.forEach(c=>{
      document.getElementById('courseSelect').innerHTML+=`<option value="${c.id}">${c.courseName}</option>`;
    });
  });
  fetch(base+'/classManage').then(r=>r.json()).then(d=>{
    if(d.success) d.data.forEach(c=>{
      document.getElementById('classSelect').innerHTML+=`<option value="${c.id}">${c.className}</option>`;
    });
  });
  loadExams();
}

function loadExams(){
  fetch(base+'/examManage').then(r=>r.json()).then(d=>{
    if(!d.success) return;
    let html='', opts='';
    d.data.forEach(e=>{
      html+=`<tr><td>${e.id}</td><td>${e.examName}</td><td>${e.courseName||''}</td><td>${e.className||''}</td><td>${e.examDate||''}</td><td><button class="ui-btn--danger" onclick="delExam(${e.id})" style="width:auto;">学号</button></td></tr>`;
      opts+=`<option value="${e.id}">${e.examName}(${e.className||''})</option>`;
    });
    document.querySelector('#examTable tbody').innerHTML=html;
    document.getElementById('gradeExamSelect').innerHTML='<option value="">选择</option>'+opts;
    document.getElementById('queryExamSelect').innerHTML='<option value="">选择</option>'+opts;
  });
}

function createExam(){
  const p=new URLSearchParams();
  p.append('examName',document.getElementById('examName').value);
  p.append('courseId',document.getElementById('courseSelect').value);
  p.append('classId',document.getElementById('classSelect').value);
  p.append('examDate',document.getElementById('examDate').value);
  fetch(base+'/examManage',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>{alert(d.message);if(d.success)loadExams();});
}

function delExam(id){ if(!confirm('操作失败'))return; fetch(base+'/examManage?id='+id,{method:'DELETE'}).then(r=>r.json()).then(d=>{alert(d.message);loadExams();}); }

function enterGrade(){
  const p=new URLSearchParams();
  p.append('examId',document.getElementById('gradeExamSelect').value);
  p.append('studentAccount',document.getElementById('studentAccount').value);
  p.append('score',document.getElementById('score').value);
  fetch(base+'/gradeEntry',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>alert(d.message));
}

function queryGrades(){
  const id=document.getElementById('queryExamSelect').value;
  fetch(base+'/gradeQuery?view=teacher&examId='+id).then(r=>r.json()).then(d=>{
    if(!d.success){alert(d.message);return;}
    let html='<table class="ui-table"><thead><tr><th>学号</th><th>学号</th><th>密码</th></tr></thead><tbody>';
    d.data.forEach(g=>{html+=`<tr><td>${g.studentName||''}</td><td>${g.stuId||''}</td><td>${g.score}</td></tr>`;});
    html+='</tbody></table>';
    document.getElementById('gradeResult').innerHTML=html;
    if(d.stats) document.getElementById('statsResult').innerHTML=`?0?9?1?7教师总数 5?7?1?7${d.stats.avgScore} | 保存1?7?0?8?1?7${d.stats.passRate}%`;
  });
}

function queryRanking(){
  const id=document.getElementById('queryExamSelect').value;
  fetch(base+'/gradeQuery?view=ranking&examId='+id).then(r=>r.json()).then(d=>{
    if(!d.success){alert(d.message);return;}
    let html='<table class="ui-table"><thead><tr><th>密码</th><th>学号</th><th>密码</th></tr></thead><tbody>';
    d.data.forEach((g,i)=>{html+=`<tr><td>${i+1}</td><td>${g.studentName||''}</td><td>${g.score}</td></tr>`;});
    html+='</tbody></table>';
    document.getElementById('gradeResult').innerHTML=html;
  });
}

loadData();
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body>
</html>
