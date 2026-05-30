<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>成绩查询</title>
<link rel="stylesheet" href="styles/ui.css">
<style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.ui-bar{display:flex;gap:8px;flex-wrap:wrap;margin-bottom:12px;}</style>
  <script src="scripts/app.js"></script>
</head>
<body class="ui-page">
<div class="ui-card ui-wide ui-fade-in" id="pageContent" style="max-width:1100px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>成绩查询</h2>

<div class="ui-bar">
  <select id="examSelect" style="flex:2;"><option value="">选择</option></select>
  <input id="stuIdFilter" placeholder="学号" style="flex:1;">
  <select id="genderFilter" style="flex:1;"><option value="">全部性别</option><option value="男">男</option><option value="女">女</option></select>
  <button class="ui-btn" type="button" onclick="queryGrades()" style="background:#2563eb;width:auto;">成绩查询</button>
  <button class="ui-btn" type="button" onclick="queryRanking()" style="background:#8b5cf6;width:auto;">排名查询</button>
  <button class="ui-btn" type="button" onclick="exportGrades()" style="background:#059669;width:auto;">导出Excel</button>
</div>

<div id="gradeResult"></div>
<div id="pagination" style="display:none;justify-content:center;gap:8px;margin-top:12px;">
  <button id="prevPage" class="ui-btn--ghost" style="padding:4px 10px;width:auto;border-radius:6px;font-size:13px;">上一页</button>
  <span id="pageInfo" style="align-self:center;font-size:14px;color:var(--muted);">1/1</span>
  <button id="nextPage" class="ui-btn--ghost" style="padding:4px 10px;width:auto;border-radius:6px;font-size:13px;">下一页</button>
</div>
<div id="statsResult" style="font-weight:bold;margin-top:8px;padding:8px;border-radius:8px;background:rgba(37,99,235,0.08);"></div>

<!-- 图表区域 -->
<div id="chartArea" style="display:none;">
<div class="chart-section"><div class="chart-title">成绩分布</div><div class="bar-chart" id="scoreDistChart"></div></div>
<div class="chart-section"><div class="chart-title">成绩分布</div><div style="display:flex;gap:20px;flex-wrap:wrap;justify-content:center;" id="overviewCards"></div></div>
</div>

<div class="toast-modal" id="toast"><div class="toast-card"><h3 id="toastTitle">系统提示</h3><p id="toastMsg"></p><button onclick="document.getElementById('toast').classList.remove('show')">知道了</button></div></div>
</div>
<div class="ui-card ui-wide ui-fade-in" id="denyCard" style="max-width:520px;display:none;text-align:center;">
  <h3 style="margin-bottom:8px;">权限不足</h3>
  <p style="color:#6b7280;line-height:1.6;">你没有访问此页面的权限，请联系管理员。</p>
  <div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
</div>
<script>function toast(t,m){document.getElementById('toastTitle').textContent=t;document.getElementById('toastMsg').textContent=m;document.getElementById('toast').classList.add('show');}
const base=(()=>{const p=window.location.pathname;const i=p.indexOf('/',1);return i===-1?'':p.substring(0,i);})();
let allGrades=[],currentPage=1,pageSize=10,currentView='grades';

function applyRolePermissions(role){
  const lower=(role||'').toLowerCase();
  document.querySelectorAll('[data-role="admin"]').forEach(el=>{el.style.display=lower==='admin'?'':'none';});
  document.querySelectorAll('[data-role="teacher"]').forEach(el=>{el.style.display=(lower==='admin'||lower==='teacher')?'':'none';});
  document.querySelectorAll('[data-role="student"]').forEach(el=>{el.style.display=lower==='student'?'':'none';});
}
function guardPage(allowed){
  const lower=(allowed.role||'').toLowerCase();
  const permit=allowed.allowedRoles.map(r=>r.toLowerCase()).includes(lower);
  document.getElementById('pageContent').style.display=permit?'':'none';
  document.getElementById('denyCard').style.display=permit?'none':'';
  return permit;
}
function checkLogin(){
  fetch(base+'/checkLogin',{credentials:'same-origin'})
    .then(r=>r.json())
    .then(d=>{
      if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
      applyRolePermissions(d.role);
      if(guardPage({allowedRoles:['admin','teacher'],role:d.role})){loadExams();}
    }).catch(()=>{window.location.href=base+'/login.jsp';});
}
function loadExams(){
  fetch(base+'/examManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let o='';
    d.data.forEach(e=>{o+=`<option value="${e.id}">${e.examName||''} (${e.className||''})</option>`;});
    document.getElementById('examSelect').innerHTML='<option value="">选择</option>'+o;
  });
}
// 教师总数 5?7
document.getElementById('prevPage').addEventListener('click',()=>{if(currentPage>1){currentPage--;renderTable();}});
document.getElementById('nextPage').addEventListener('click',()=>{const max=Math.ceil(allGrades.length/pageSize);if(currentPage<max){currentPage++;renderTable();}});

function renderTable(){
  const container=document.getElementById('gradeResult');
  if(!allGrades||allGrades.length===0){container.innerHTML='<p style="text-align:center;color:var(--muted);padding:20px;"></p>';document.getElementById('pagination').style.display='none';return;}
  const max=Math.ceil(allGrades.length/pageSize);
  if(currentPage>max)currentPage=max;
  if(currentPage<1)currentPage=1;
  const start=(currentPage-1)*pageSize,end=Math.min(start+pageSize,allGrades.length);
  const pageData=allGrades.slice(start,end);
  const isRanking=currentView==='ranking';
  let h=isRanking?'<table class="ui-table"><thead><tr><th>排名</th><th>学号</th><th>姓名</th><th>成绩</th></tr></thead>':'<table class="ui-table"><thead><tr><th>学号</th><th>姓名</th><th>成绩</th></tr></thead>';
  pageData.forEach((g,i)=>{
    const score=g.score==null?'':g.score;
    const color=score!==''&&score<60?'#ef4444':(score!==''&&score>=90?'#16a34a':'#0f172a');
    if(isRanking){
      h+=`<tr><td>${start+i+1}</td><td>${g.stuId||''}</td><td>${g.studentName||''}</td><td style="color:${color};font-weight:600;">${score}</td></tr>`;
    }else{
      h+=`<tr><td>${g.stuId||''}</td><td>${g.studentName||''}</td><td style="color:${color};font-weight:600;">${score}</td></tr>`;
    }
  });
  h+='</table>';
  container.innerHTML=h;
  document.getElementById('pagination').style.display='flex';
  document.getElementById('pageInfo').textContent=currentPage+'/'+max;
  document.getElementById('prevPage').disabled=currentPage===1;
  document.getElementById('nextPage').disabled=currentPage===max;
  document.getElementById('prevPage').style.opacity=currentPage===1?'0.5':'1';
  document.getElementById('nextPage').style.opacity=currentPage===max?'0.5':'1';
}

function renderCharts(data){
  document.getElementById('chartArea').style.display='block';
  // 密码电话0?2?1?7教师总数 5?8?0?0
  const ranges=[{label:'90-100',min:90,max:100},{label:'80-89',min:80,max:89},{label:'70-79',min:70,max:79},{label:'60-69',min:60,max:69},{label:'0-59',min:0,max:59}];
  const counts=ranges.map(r=>data.filter(g=>{const s=parseFloat(g.score);return!isNaN(s)&&s>=r.min&&s<=r.max;}).length);
  const maxCount=Math.max(...counts,1);
  const barColors=['#22c55e','#3b82f6','#8b5cf6','#f59e0b','#ef4444'];
  let chartHtml='';
  ranges.forEach((r,i)=>{
    const hVal=counts[i]/maxCount*180;
    chartHtml+=`<div class="bar"><div class="bar-inner" style="height:${Math.max(hVal,4)}px;background:${barColors[i]};"></div><div class="bar-label">${r.label}</div><div style="font-size:12px;font-weight:600;">${counts[i]}人</div></div>`;
  });
  document.getElementById('scoreDistChart').innerHTML=chartHtml;

  // 学号1?7?0?2
  const scores=data.map(g=>parseFloat(g.score)).filter(s=>!isNaN(s));
  const avg=(scores.reduce((a,b)=>a+b,0)/scores.length).toFixed(1);
  const pass=scores.filter(s=>s>=60).length;
  const passRate=(pass/scores.length*100).toFixed(1);
  const maxScore=Math.max(...scores,0);
  const minScore=Math.min(...scores,0);
  document.getElementById('overviewCards').innerHTML=
    `<div style="background:rgba(37,99,235,0.1);border-radius:12px;padding:20px;min-width:120px;text-align:center;"><div style="font-size:13px;color:#6b7280;">暂无成绩</div><div style="font-size:28px;font-weight:700;color:#2563eb;">${avg}</div></div>`+
    `<div style="background:rgba(22,163,74,0.1);border-radius:12px;padding:20px;min-width:120px;text-align:center;"><div style="font-size:13px;color:#6b7280;">保存</div><div style="font-size:28px;font-weight:700;color:#16a34a;">${passRate}%</div></div>`+
    `<div style="background:rgba(139,92,246,0.1);border-radius:12px;padding:20px;min-width:120px;text-align:center;"><div style="font-size:13px;color:#6b7280;">加载中...</div><div style="font-size:28px;font-weight:700;color:#8b5cf6;">${maxScore}</div></div>`+
    `<div style="background:rgba(239,68,68,0.1);border-radius:12px;padding:20px;min-width:120px;text-align:center;"><div style="font-size:13px;color:#6b7280;">暂无数据</div><div style="font-size:28px;font-weight:700;color:#ef4444;">${minScore}</div></div>`;
}

function queryGrades(){
  const id=document.getElementById('examSelect').value;
  if(!id){toast('提示', '请先选择考试');return;}
  const stuId=document.getElementById('stuIdFilter').value.trim();
  const gender=document.getElementById('genderFilter').value;
  let url=base+'/gradeQuery?view=teacher&examId='+id;
  if(stuId)url+='&stuId='+stuId;
  if(gender)url+='&gender='+gender;
  fetch(url).then(r=>r.json()).then(d=>{
    if(!d.success){toast('查询失败', d.message);return;}
    allGrades=d.data||[];
    currentPage=1;currentView='grades';
    renderTable();
    if(d.stats)document.getElementById('statsResult').innerHTML='平均分 <b>'+d.stats.avgScore+'</b> | 密码 <b>'+d.stats.passRate+'%</b> | 人数: <b>'+(d.data?d.data.length:0)+'</b>';
    if(allGrades.length>0)renderCharts(allGrades);else document.getElementById('chartArea').style.display='none';
  });
}
function queryRanking(){
  const id=document.getElementById('examSelect').value;
  if(!id){toast('提示', '请先选择考试');return;}
  fetch(base+'/gradeQuery?view=ranking&examId='+id).then(r=>r.json()).then(d=>{
    if(!d.success){toast('查询失败', d.message);return;}
    allGrades=d.data||[];
    currentPage=1;currentView='ranking';
    renderTable();
    document.getElementById('statsResult').innerHTML='';
    if(allGrades.length>0)renderCharts(allGrades);else document.getElementById('chartArea').style.display='none';
  });
}
function exportGrades(){
  const id=document.getElementById('examSelect').value;
  if(!id){toast('提示', '请先选择考试');return;}
  window.open(base+'/exportGrades?examId='+id);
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

