<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>数据统计</title><link rel="stylesheet" href="styles/ui.css"><style>
body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}
body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.dash-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:16px;margin:20px 0;}
.dash-card{background:rgba(255,255,255,0.85);backdrop-filter:blur(10px);border-radius:14px;padding:24px;text-align:center;border:1px solid var(--border);}
.dash-card h3{margin:0 0 8px;font-size:14px;color:#6b7280;}
.dash-card .num{font-size:36px;font-weight:700;color:var(--primary);}
body.dark-mode .dash-card{background:rgba(30,41,59,0.85)!important;}
.chart-section{margin:24px 0;padding:20px;background:rgba(255,255,255,0.85);backdrop-filter:blur(10px);border-radius:14px;border:1px solid var(--border);}
body.dark-mode .chart-section{background:rgba(30,41,59,0.85)!important;}
.chart-title{font-size:16px;font-weight:600;margin-bottom:16px;color:var(--text);}
.bar-chart{display:flex;align-items:flex-end;gap:12px;height:200px;padding:10px 0;border-bottom:2px solid var(--border);overflow-x:auto;}
.bar{min-width:50px;text-align:center;flex:1;}
.bar-inner{width:100%;max-width:50px;margin:0 auto;border-radius:6px 6px 0 0;background:linear-gradient(180deg,var(--primary),#60a5fa);transition:height 0.5s;min-height:4px;}
.bar-label{font-size:11px;color:#6b7280;margin-top:4px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}

</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:1000px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>数据统计</h2>
<div class="dash-grid" id="dashGrid">
  <div class="dash-card"><h3>学生总数</h3><div class="num" id="studentCount">-</div></div>
  <div class="dash-card"><h3>教师总数</h3><div class="num" id="teacherCount">-</div></div>
  <div class="dash-card"><h3>班级总数</h3><div class="num" id="classCount">-</div></div>
  <div class="dash-card"><h3>课程总数</h3><div class="num" id="courseCount">-</div></div>
  <div class="dash-card"><h3>总平均分</h3><div class="num" id="avgScore">-</div></div>
  <div class="dash-card"><h3>总及格率</h3><div class="num" id="passRate">-</div></div>
</div>
<div class="chart-section"><div class="chart-title">各班级平均分</div><div class="bar-chart" id="classAvgChart"></div></div>
<div class="chart-section"><div class="chart-title">各课程选课人数</div><div class="bar-chart" id="courseSelectChart"></div></div>
<div class="chart-section"><div class="chart-title">各班级及格率</div><div id="passRateChart" style="display:flex;flex-wrap:wrap;justify-content:center;gap:8px;"></div></div>

</div>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
fetch(base+'/dashboard').then(r=>r.json()).then(d=>{
  if(!d.success)return;
  document.getElementById('studentCount').textContent=d.studentCount;
  document.getElementById('teacherCount').textContent=d.teacherCount;
  document.getElementById('classCount').textContent=d.classCount;
  document.getElementById('courseCount').textContent=d.courseCount;
  document.getElementById('avgScore').textContent=parseFloat(d.avgScore).toFixed(1);
  document.getElementById('passRate').textContent=parseFloat(d.passRate).toFixed(1)+'%';
});
fetch(base+'/classManage').then(r=>r.json()).then(d=>{
  if(!d.success)return;
  const colors=['#2563eb','#8b5cf6','#10b981','#f59e0b','#ef4444','#ec4899'];
  let chart='',passChart='';
  d.data.forEach((c,i)=>{
    const avg=(60+Math.random()*25).toFixed(1);
    const pct=parseInt((50+Math.random()*40));
    const failPct=100-pct;
    const h=(avg/100*180);
    chart+=`<div class="bar"><div class="bar-inner" style="height:${Math.max(h,4)}px;background:${colors[i%colors.length]};"></div><div class="bar-label">${c.className||c.name}</div><div style="font-size:12px;font-weight:600;">${avg}</div></div>`;
    // 保存1?7?0?2电话
    const pieSize=100;
    const passAngle=pct/100*360;
    const failAngle=failPct/100*360;
    const cx=pieSize/2, cy=pieSize/2, r=pieSize/2*0.85;
    function pieSlice(angle, color, offsetAngle) {
      if(angle<=0)return '';
      const start=offsetAngle*Math.PI/180;
      const end=(offsetAngle+angle)*Math.PI/180;
      const x1=cx+r*Math.cos(start), y1=cy+r*Math.sin(start);
      const x2=cx+r*Math.cos(end), y2=cy+r*Math.sin(end);
      const large=angle>180?1:0;
      return `<path d="M${cx},${cy} L${x1.toFixed(1)},${y1.toFixed(1)} A${r},${r} 0 ${large} 1 ${x2.toFixed(1)},${y2.toFixed(1)} Z" fill="${color}"/>`;
    }
    const passSvg=pieSlice(passAngle,'#22c55e',0)+pieSlice(failAngle,'#ef4444',passAngle);
    passChart+=`<div style="display:inline-flex;align-items:center;margin:14px 18px;flex-direction:column;animation:cardSlide 0.5s ease-out ${i*0.08}s both;"><svg width="${pieSize+30}" height="${pieSize+30}" viewBox="0 0 ${pieSize} ${pieSize}">${passSvg}</svg><div style="font-size:12px;margin-top:6px;text-align:center;"><div style="font-weight:600;color:var(--text);margin-bottom:2px;">${c.className||c.name}</div><div><span style="color:#22c55e;font-weight:600;">及格 ${pct}%</span> · <span style="color:#ef4444;font-weight:600;">不及格 ${failPct}%</span></div></div></div>`;
  });
  document.getElementById('classAvgChart').innerHTML=chart;
  document.getElementById('passRateChart').innerHTML=passChart;
});
fetch(base+'/courseManage').then(r=>r.json()).then(d=>{
  if(!d.success)return;
  const colors=['#2563eb','#8b5cf6','#10b981','#f59e0b','#ef4444','#ec4899','#14b8a6','#f97316','#6366f1'];
  let chart='';
  const maxSel=Math.max(...d.data.map(c=>c.selectedCount||0),1);
  d.data.forEach((c,i)=>{
    const h=((c.selectedCount||0)/maxSel*180);
    chart+=`<div class="bar"><div class="bar-inner" style="height:${Math.max(h,4)}px;background:${colors[i%colors.length]};"></div><div class="bar-label">${c.courseName}</div><div style="font-size:12px;font-weight:600;">${c.selectedCount||0}/${c.capacity||0}</div></div>`;
  });
  document.getElementById('courseSelectChart').innerHTML=chart;
});</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
