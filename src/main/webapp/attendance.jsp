<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>考勤管理</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:1000px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>考勤管理</h2>
<div class="ui-bar">
<select id="examSelect" style="flex:1;"><option value="">请选择课程</option></select>
<input type="date" id="datePicker" style="padding:9px 12px;border:1.5px solid var(--border);border-radius:var(--radius-sm);font-size:13px;outline:none;">
<button class="ui-btn" onclick="loadAttendance()" style="width:auto;">查询</button>
</div>
<table class="ui-table"><thead><tr><th>学号</th><th>姓名</th><th>课程</th><th>状态</th></tr></thead><tbody id="attBody"></tbody></table>
</div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
  const role=(d.role||'').toLowerCase();
  if(role==='student'){window.location.href=base+'/login.jsp';return;}
  loadCourses();
});
function loadCourses(){
  fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let o='';d.data.forEach(c=>{o+=`<option value="${c.id}">${c.courseName}</option>`;});
    document.getElementById('examSelect').innerHTML='<option value="">请选择课程</option>'+o;
    const sel=document.getElementById('examSelect');
    if(sel.options.length>1){sel.selectedIndex=1;}
    loadAttendance();
  });
}
function loadAttendance(){
  const courseId=document.getElementById('examSelect').value;
  if(!courseId){alert('请选择课程');return;}
  const dateVal=document.getElementById('datePicker').value;
  let url=base+'/attendance?courseId='+courseId;
  if(dateVal)url+='&date='+dateVal;
  fetch(url).then(r=>r.json()).then(d=>{
    if(!d.success){document.getElementById('attBody').innerHTML='<tr><td colspan="4">'+d.message+'</td></tr>';return;}
    const data=d.data||[];
    let h='';data.forEach(a=>{
      const statusMap={'normal':'正常','late':'迟到','absent':'缺勤','leave':'请假'};
      const statusText=statusMap[a.status]||'未知';
      const statusColors={'normal':'#16a34a','late':'#d97706','absent':'#ef4444','leave':'#6366f1'};
      h+=`<tr><td>${a.stuId||''}</td><td>${a.studentName||''}</td><td>${a.date||''}</td>
      <td style="color:${statusColors[a.status]||'#6b7280'};font-weight:600;">${statusText}</td></tr>`;
    });document.getElementById('attBody').innerHTML=h||'<tr><td colspan="4"></td></tr>';
  });
}
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
