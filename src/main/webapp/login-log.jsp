<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>登录日志</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.ui-bar{display:flex;gap:10px;flex-wrap:wrap;margin-bottom:15px;}</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>登录日志</h2>
<table class="ui-table"><thead><tr><th>账号</th><th>IP</th><th>时间</th><th>状态</th><th>失败原因</th></tr></thead><tbody id="logBody"></tbody></table></div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn||(d.role||'').toLowerCase()!=='admin'){window.location.href=base+'/login.jsp';}
  loadLogs();
});
function loadLogs(){
  fetch(base+'/loginLog').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';d.data.forEach(l=>{
      h+=`<tr><td>${l.account}</td><td>${l.ip}</td><td>${l.time}</td>
      <td style="color:${l.success?'#16a34a':'#ef4444'};">${l.success?'成功':'失败'}</td><td>${l.failReason||''}</td></tr>`;
    });document.getElementById('logBody').innerHTML=h||'<tr><td colspan="5">暂无数据</td></tr>';
  });
}
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
