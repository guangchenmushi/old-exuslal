<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>作业管理</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><div class="ui-card ui-wide ui-fade-in" style="max-width:900px;">
<div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div>
<h2>作业管理</h2>
<div id="hwList"><p style="text-align:center;color:#6b7280;">加载中...</p></div>
<div id="createForm" style="display:none;margin-top:20px;">
<h3>发布作业</h3>
<input id="title" placeholder="作业标题" style="width:100%;padding:10px;margin:6px 0;border-radius:8px;border:1px solid var(--border);box-sizing:border-box;">
<textarea id="content" placeholder="作业内容" style="width:100%;padding:10px;margin:6px 0;border-radius:8px;border:1px solid var(--border);min-height:80px;box-sizing:border-box;"></textarea>
<div style="display:flex;gap:10px;flex-wrap:wrap;">
<select id="courseSelect" style="flex:1;padding:8px;border-radius:8px;border:1px solid var(--border);"><option value="">请选择课程</option></select>
<select id="classSelect" style="flex:1;padding:8px;border-radius:8px;border:1px solid var(--border);"><option value="">请选择班级</option></select>
<input type="datetime-local" id="deadline" style="flex:1;padding:8px;border-radius:8px;border:1px solid var(--border);"></div>
<button class="ui-btn" onclick="createHw()" style="margin-top:10px;">发布</button></div>
<div id="submitForm" style="display:none;margin-top:20px;"><h3>提交作业</h3>
<textarea id="submitContent" placeholder="作业内容" style="width:100%;padding:10px;border-radius:8px;border:1px solid var(--border);min-height:80px;box-sizing:border-box;"></textarea>
<input type="hidden" id="submitHwId"><button class="ui-btn" onclick="submitHw()">提交作业</button></div></div>

<!-- 提交详情弹窗 -->
<div class="ui-modal" id="submissionModal">
  <div class="ui-modal-overlay" onclick="document.getElementById('submissionModal').classList.remove('show')"></div>
  <div class="ui-modal-card">
    <h3 id="submissionModalTitle" style="margin:0 0 12px;">作业提交详情</h3>
    <div style="margin-bottom:10px;" id="submissionStats"></div>
    <table class="ui-table"><thead><tr><th>学号</th><th>姓名</th><th>状态</th></tr></thead><tbody id="submissionBody"></tbody></table>
    <button class="ui-btn" onclick="document.getElementById('submissionModal').classList.remove('show')" style="margin-top:12px;width:auto;">关闭</button>
  </div>
</div>

<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
let currentRole='',currentClassId=null,currentAccount='';
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
  currentRole=(d.role||'').toLowerCase();
  currentClassId=d.classId;
  currentAccount=d.account||'';
  if(currentRole==='teacher'){document.getElementById('createForm').style.display='block';loadCourseOptions();loadClassOptions();}
  if(currentRole==='student')document.getElementById('submitForm').style.display='block';
  loadHomework();
});
function loadCourseOptions(){fetch(base+'/courseManage').then(r=>r.json()).then(d=>{if(!d.success)return;let o='';d.data.forEach(c=>{if(currentRole==='teacher' && c.teacherAccount!==currentAccount)return;o+=`<option value="${c.id}">${c.courseName}</option>`;});document.getElementById('courseSelect').innerHTML='<option value="">请选择课程</option>'+o;});}
function loadClassOptions(){fetch(base+'/classManage').then(r=>r.json()).then(d=>{if(!d.success)return;let o='';d.data.forEach(c=>{o+=`<option value="${c.id}">${c.className}</option>`;});document.getElementById('classSelect').innerHTML='<span>加载中</span>'+o;});}
function loadHomework(){
  fetch(base+'/homework').then(r=>r.json()).then(d=>{
    if(!d.success)return;
    let h='';d.data.forEach(hw=>{
      const expired=new Date(hw.deadline)<new Date();
      h+=`<div class="hw-item"><h3 style="margin:0 0 4px;">${hw.title}</h3>
      <small style="color:#6b7280;">${hw.courseName||''} · ${hw.className||''} · ${hw.teacherName||''} · 截止:${hw.deadline}${expired?' <span style="color:#ef4444;">已过期</span>':''}</small>
      <p>${hw.content||''}</p>
      <div style="margin-top:8px;display:flex;gap:8px;flex-wrap:wrap;">`;
      if(currentRole==='student'&&!expired){
        h+=`<button class="ui-btn" style="padding:4px 10px;font-size:12px;width:auto;" onclick="showSubmit(${hw.id})">提交作业</button>`;
      }
      if(currentRole==='admin'||currentRole==='teacher'){
        h+=`<button class="ui-btn ui-btn--ghost" style="padding:4px 10px;font-size:12px;width:auto;" onclick="viewSubmissions(${hw.id},${hw.classId})">查看提交</button>`;
      }
      h+=`</div></div>`;
    });document.getElementById('hwList').innerHTML=h||'<p>暂无作业</p>';
  });
}
function showSubmit(id){document.getElementById('submitHwId').value=id;document.getElementById('submitForm').style.display='block';}
function submitHw(){
  const p=new URLSearchParams();p.append('homeworkId',document.getElementById('submitHwId').value);
  p.append('content',document.getElementById('submitContent').value);
  fetch(base+'/homework',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);if(d.success)loadHomework();});
}
function viewSubmissions(homeworkId,classId){
  document.getElementById('submissionModalTitle').textContent='作业提交详情';
  document.getElementById('submissionBody').innerHTML='<tr><td colspan="3">加载中...</td></tr>';
  document.getElementById('submissionStats').innerHTML='';
  document.getElementById('submissionModal').classList.add('show');
  fetch(base+'/homework?view=submissions&homeworkId='+homeworkId+'&classId='+classId)
    .then(r=>r.json()).then(d=>{
      if(!d.success){document.getElementById('submissionBody').innerHTML='<span>加载中</span>';return;}
      const data=d.data||[];
      const submitted=data.filter(s=>s.submitted).length;
      const total=data.length;
      document.getElementById('submissionStats').innerHTML='<span style="color:#16a34a;font-weight:600;">已提交 '+submitted+'/'+total+'</span> | <span style="color:#ef4444;font-weight:600;">未提交 '+(total-submitted)+'</span>';
      let h='';
      data.forEach(s=>{
        h+=`<tr><td>${s.stuId||''}</td><td>${s.name||''}</td><td style="color:${s.submitted?'#16a34a':'#ef4444'};font-weight:600;">${s.submitted?'已提交' : '未提交'}</td></tr>`;
      });
      document.getElementById('submissionBody').innerHTML=h||'<tr><td colspan="3">暂无提交记录</td></tr>';
    }).catch(()=>{document.getElementById('submissionBody').innerHTML='<span>加载中</span>';});
}
function submitHw(){
  const p=new URLSearchParams();p.append('homeworkId',document.getElementById('submitHwId').value);
  p.append('content',document.getElementById('submitContent').value);
  fetch(base+'/homework',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);if(d.success)loadHomework();});
}
function createHw(){
  const p=new URLSearchParams();p.append('title',document.getElementById('title').value);
  p.append('content',document.getElementById('content').value);p.append('courseId',document.getElementById('courseSelect').value);
  p.append('classId',document.getElementById('classSelect').value);p.append('deadline',document.getElementById('deadline').value);
  fetch(base+'/homework',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);if(d.success)loadHomework();});
}
</script>
<script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
