<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>成绩趋势</title><link rel="stylesheet" href="styles/ui.css"><style>
body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>成绩趋势</h2>
<div id="teacherView" style="display:none;margin-bottom:16px;">
<select id="examSelect" style="padding:8px;border-radius:8px;border:1px solid var(--border);margin-right:8px;"><option value="">请选择考试</option></select>
<button class="ui-btn" onclick="loadClassStats()">查看班级统计</button>
</div>
<div id="studentView"><div class="chart-section"><div class="bar-chart" id="chart"></div></div>
<table class="ui-table" style="margin-top:20px;"><thead><tr><th>考试名称</th><th>成绩</th><th>班级</th></tr></thead><tbody id="trendBody"></tbody></table></div>
<div id="classStats" style="margin-top:20px;display:none;"><h3>班级成绩分布</h3><div id="classChart" class="bar-chart"></div></div>
</div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
let currentRole='',currentAccount='',classId=null;
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
  currentRole=(d.role||'').toLowerCase();currentAccount=d.account||'';classId=d.classId;
  if(currentRole==='student'){window.location.href=base+'/my-grades.jsp';return;}
  if(currentRole==='admin'||currentRole==='teacher'){
    document.getElementById('teacherView').style.display='block';
    document.getElementById('studentView').style.display='none';
    loadExamOptions();
  }
});
function loadExamOptions(){
  fetch(base+'/examManage').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let o='';d.data.forEach(e=>{o+=`<option value="${e.id}">${e.examName}</option>`;});
    document.getElementById('examSelect').innerHTML='<option value="">请选择考试</option>'+o;
  });
}
function loadStudentGrades(){
  fetch(base+'/gradeQuery?view=student').then(r=>r.json()).then(d2=>{
    if(!d2.success||!d2.data){document.getElementById('trendBody').innerHTML='<tr><td colspan="3">暂无成绩数据</td></tr>';return;}
    const data=d2.data;
    let h='',chart='',maxScore=100;
    data.forEach((g,i)=>{
      const score=g.score||0;
      const pct=(score/maxScore*180);
      h+=`<tr><td>${g.examName||''}</td><td style="font-weight:600;color:${score>=60?'#16a34a':'#ef4444'};">${score}</td><td style="color:#6b7280;">-</td></tr>`;
      chart+=`<div class="bar"><div class="bar-inner" style="height:${Math.max(pct,4)}px;background:${score>=60?'linear-gradient(180deg,#2563eb,#60a5fa)':'linear-gradient(180deg,#ef4444,#fca5a5)'};"></div><div class="bar-label">${g.examName?g.examName.substring(0,6)+'..':''}</div><div style="font-size:12px;font-weight:600;">${score}</div></div>`;
    });
    document.getElementById('chart').innerHTML=chart;
    document.getElementById('trendBody').innerHTML=h||'<tr><td colspan="3">暂无成绩数据</td></tr>';
  });
}
function loadClassStats(){
  const examId=document.getElementById('examSelect').value;
  if(!examId){alert('请选择考试');return;}
  fetch(base+'/gradeQuery?view=ranking&examId='+examId).then(r=>r.json()).then(d=>{
    if(!d.success||!d.data){document.getElementById('classStats').style.display='none';return;}
    document.getElementById('classStats').style.display='block';
    const data=d.data;let chart='';const maxScore=100;
    data.forEach((g,i)=>{
      const score=g.score||0;const pct=(score/maxScore*180);
      const isMe=g.studentAccount===currentAccount;
      chart+=`<div class="bar"><div class="bar-inner" style="height:${Math.max(pct,4)}px;background:${isMe?'linear-gradient(180deg,#f59e0b,#fbbf24)':score>=60?'linear-gradient(180deg,#2563eb,#60a5fa)':'linear-gradient(180deg,#ef4444,#fca5a5)'};border:${isMe?'3px solid #f59e0b':'none'};"></div><div class="bar-label">${g.studentName||g.studentAccount}</div><div style="font-size:12px;font-weight:600;">${score}</div></div>`;
    });
    document.getElementById('classChart').innerHTML=chart;
  });
}
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
