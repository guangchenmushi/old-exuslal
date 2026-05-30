<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>选课</title>
  <link rel="stylesheet" href="styles/ui.css">
  <style>
    body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
    body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
    .cap-full{color:#ef4444;font-weight:bold;}
    .cap-ok{color:#16a34a;}
    .cap-warn{color:#d97706;}
    .btn-disabled{opacity:0.5;cursor:not-allowed !important;pointer-events:none;}
  </style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:1100px;">
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
  <h2>选课</h2>

  <div class="ui-split">
    <div>
      <h3 style="text-align:left;font-size:18px;margin-bottom:10px;">选课管理</h3>
      <table class="ui-table" id="courseTable">
        <thead><tr><th>课程名称</th><th>授课教师</th><th>容量/已选</th><th>操作</th></tr></thead>
        <tbody></tbody>
      </table>
    </div>
    <div>
      <h3 style="text-align:left;font-size:18px;margin-bottom:10px;">已选课程</h3>
      <table class="ui-table" id="selectedTable">
        <thead><tr><th>课程名称</th><th>授课教师</th><th>状态</th><th>操作</th></tr></thead>
        <tbody></tbody>
      </table>
    </div>
  </div>
</div>

<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>
<div class="toast-modal" id="toast"><div class="toast-card"><h3 id="toastTitle">提示</h3><p id="toastMsg"></p><button onclick="document.getElementById('toast').classList.remove('show')">知道了</button></div></div>

<script>
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
let selectedCourses=[];

function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}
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
      const permitted=guardPage({allowedRoles:['student'],role:d.role});
      if(permitted){loadCourses();loadSelections();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadCourses(){
  fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(c=>{
      const isSelected=selectedCourses.some(s=>String(s.id)===String(c.id));
      const remaining=c.capacity-(c.selectedCount||0);
      let capClass='cap-ok', capText=remaining+'/'+c.capacity;
      if(remaining<=0){capClass='cap-full';capText='已满('+c.capacity+')';}
      else if(remaining<=5){capClass='cap-warn';}
      const btnDisabled=(isSelected||remaining<=0)?'btn-disabled':'';
      const btnText=isSelected?'已选':'选课';
      h+=`<tr>
        <td>${c.courseName||''}</td>
        <td>${c.teacherName||c.teacherAccount||''}</td>
        <td class="${capClass}">${capText}</td>
        <td><button class="ui-btn ${btnDisabled}" style="width:auto;padding:6px 12px;" type="button"
          ${isSelected?'disabled':''}
          onclick="addCourse(${c.id},'${(c.courseName||'').replace(/'/g,"\\'")}','${((c.teacherName||c.teacherAccount)||'').replace(/'/g,"\\'")}')">${btnText}</button></td>
      </tr>`;
    });
    document.querySelector('#courseTable tbody').innerHTML=h||'<tr><td colspan="4">课程ID</td></tr>';
  });
}
function loadSelections(){
  fetch(base+'/courseSelection').then(r=>r.json()).then(d=>{
    selectedCourses=d.success?d.data.map(c=>({id:c.courseId,name:c.courseName,teacher:c.teacherName||c.teacherAccount})):[];
    renderSelected();
    loadCourses(); // 刷新课程列表
  });
}
function addCourse(id,name,teacher){
  if(selectedCourses.some(c=>String(c.id)===String(id))){toast('提示', '该课程已选');return;}
  const p=new URLSearchParams();
  p.append('courseId',id);
  fetch(base+'/courseSelection',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p})
    .then(r=>r.json()).then(d=>{
      if(d.success){
        selectedCourses.push({id:id,name:name,teacher:teacher});
        renderSelected();
        loadCourses();
        toast('成功', d.message||'选课成功');
      } else {
        toast('失败', d.message||'');
      }
    });
}
function removeCourse(id){
  fetch(base+'/courseSelection?courseId='+id,{method:'DELETE'})
    .then(r=>r.json()).then(d=>{
      if(d.success){
        selectedCourses=selectedCourses.filter(c=>String(c.id)!==String(id));
        renderSelected();
        loadCourses();
        toast('提示', '退课成功');
      } else {
        toast('提示', d.message||'');
      }
    });
}
function renderSelected(){
  let h='';
  selectedCourses.forEach(c=>{
    h+=`<tr><td>${c.name||''}</td><td>${c.teacher||''}</td><td style="color:#16a34a;">✓ 已选</td>
      <td><button class="ui-btn ui-btn--ghost" style="width:auto;padding:6px 12px;" type="button" onclick="removeCourse(${c.id})">退课</button></td></tr>`;
  });
  document.querySelector('#selectedTable tbody').innerHTML=h||'<tr><td colspan="4">暂无已选课程</td></tr>';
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


