<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>公告</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>公告</h2>
<div id="announcementList"></div>
<div id="adminForm" style="display:none;margin-top:20px;">
<h3>发布公告</h3>
<input id="title" placeholder="公告标题" style="width:100%;padding:10px;margin:6px 0;border-radius:8px;border:1px solid var(--border);box-sizing:border-box;">
<textarea id="content" placeholder="公告内容" style="width:100%;padding:10px;margin:6px 0;border-radius:8px;border:1px solid var(--border);min-height:100px;box-sizing:border-box;"></textarea>
<select id="targetRole" style="padding:10px;border-radius:8px;border:1px solid var(--border);margin:6px 0;"><option value="all">全部</option><option value="student">学生</option><option value="teacher">教师</option></select>
<button class="ui-btn" onclick="publish()">发布</button></div></div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
let currentRole='';
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
  currentRole=(d.role||'').toLowerCase();
  if(currentRole==='admin')document.getElementById('adminForm').style.display='block';
  loadAnnouncements();
});
function loadAnnouncements(){
  fetch(base+'/announcement').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';d.data.forEach(a=>{
      h+=`<div class="ann-item"><small style="color:#6b7280;">${a.publisherName} · ${a.publishTime}</small>
      <h3 style="margin:6px 0;">${a.title}</h3><p style="color:#374151;">${a.content}</p>
      ${currentRole==='admin'?`<button class="ui-btn" style="padding:4px 10px;font-size:12px;width:auto;" onclick="del(${a.id})">删除</button>`:''}</div>`;
    });document.getElementById('announcementList').innerHTML=h||'<p>暂无公告</p>';
  });
}
function publish(){
  const p=new URLSearchParams();
  p.append('title',document.getElementById('title').value);
  p.append('content',document.getElementById('content').value);
  p.append('targetRole',document.getElementById('targetRole').value);
  fetch(base+'/announcement',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);if(d.success)loadAnnouncements();});
}
function del(id){fetch(base+'/announcement?id='+id,{method:'DELETE'}).then(r=>r.json()).then(d=>{alert(d.message);loadAnnouncements();});}
</script><script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
