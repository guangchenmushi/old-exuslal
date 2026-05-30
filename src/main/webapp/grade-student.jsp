<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>我的成绩单</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>我的成绩单</h2>
<div id="gradeResult" style="margin-top:12px;"></div>
</div>
<script>const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
fetch(base+'/gradeQuery?view=student').then(r=>r.json()).then(d=>{
  if(!d.success){document.getElementById('gradeResult').innerHTML='<span>加载中</span>';return;}
  let h='<table class="ui-table"><thead><tr><th>考试</th><th>班级</th><th>成绩</th></tr></thead><tbody>';
  d.data.forEach(g=>{const s=g.score||0;h+=`<tr><td>${g.examName||'未知考试'}</td><td>${g.className||''}</td><td style="font-weight:700;color:${s>=60?'var(--success)':'var(--danger)'};">${s}</td></tr>`;});
  h+='</tbody></table>';
  if(!d.data.length)h='<div style="text-align:center;padding:40px;color:var(--text-secondary);">暂无成绩数据<br><small>请联系教师录入成绩</small></div>';
  document.getElementById('gradeResult').innerHTML=h;
}).catch(()=>{document.getElementById('gradeResult').innerHTML='<span>加载中</span>';});
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body>
</html>

