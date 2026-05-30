<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>我的成绩</title>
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
  <h2>我的成绩</h2>
  <table class="ui-table" id="gradeTable">
    <thead><tr><th>考试</th><th>班级</th><th>成绩</th></tr></thead>
    <tbody></tbody>
  </table>
</div>

<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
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
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      const permitted=guardPage({allowedRoles:['student'],role:d.role});
      if(permitted){loadGrades();}
    })
    .catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadGrades(){
  fetch(base+'/gradeQuery?view=student').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';
    d.data.forEach(g=>{
      const score=g.score==null?'':g.score;
      const color=score!=='' && score<60?'#ef4444':(score!=='' && score>=90?'#16a34a':'#0f172a');
      h+=`<tr><td>${g.examName||''}</td><td>${g.className||''}</td><td style="color:${color};font-weight:600;">${score}</td></tr>`;
    });
    document.querySelector('#gradeTable tbody').innerHTML=h||'<tr><td colspan="3">暂无成绩数据</td></tr>';
  });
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


