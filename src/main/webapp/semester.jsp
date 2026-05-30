<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>学期管理</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.ui-bar{display:flex;gap:10px;flex-wrap:wrap;margin-bottom:15px;}
.ui-bar input,.ui-bar select{padding:8px;border-radius:var(--radius-sm);border:1.5px solid var(--border);font-size:13px;outline:none;}
</style>  <script src="scripts/app.js"></script>
</head>
<body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:800px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>学期管理</h2>
<table class="ui-table"><thead><tr><th>ID</th><th>学期名称</th><th>开始日期</th><th>结束日期</th><th>当前</th><th>操作</th></tr></thead><tbody id="semesterBody"></tbody></table>
<h3>添加学期</h3><div class="ui-bar">
<input id="sname" placeholder="学期名称" style="flex:2;">
<input id="sstart" type="date" style="flex:1;">
<input id="send" type="date" style="flex:1;">
<button class="ui-btn" onclick="addSemester()" style="width:auto;">确认</button></div></div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn||(d.role||'').toLowerCase()!=='admin'){window.location.href=base+'/login.jsp';}
  load();
});
function load(){
  fetch(base+'/semester').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';d.data.forEach(s=>{
      const cur=s.isCurrent?'<span style="color:var(--success);font-weight:600;">✓ 当前学期</span>':'<button class="ui-btn--ghost" style="padding:4px 10px;font-size:12px;" onclick="setCur('+s.id+')">设为当前</button>';
      h+=`<tr><td>${s.id}</td><td>${s.name}</td><td>${s.startDate}</td><td>${s.endDate}</td><td>${s.isCurrent?'<span style="color:var(--success);font-weight:600;">✓</span>':''}</td><td>${cur}</td></tr>`;
    });document.getElementById('semesterBody').innerHTML=h||'<tr><td colspan="6">暂无数据</td></tr>';
  });
}
function addSemester(){
  const p=new URLSearchParams();p.append('name',document.getElementById('sname').value);
  p.append('startDate',document.getElementById('sstart').value);p.append('endDate',document.getElementById('send').value);
  fetch(base+'/semester',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);if(d.success)load();});
}
function setCur(id){const p=new URLSearchParams();p.append('id',id);p.append('action','setCurrent');fetch(base+'/semester',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);load();});}
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
