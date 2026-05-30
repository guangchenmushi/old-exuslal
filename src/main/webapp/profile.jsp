<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1.0"><title>修改资料</title><link rel="stylesheet" href="styles/ui.css"><style>body.ui-page{background-size:cover;background-position:center;background-attachment:fixed;}body::before{content:'';position:fixed;inset:0;background:rgba(15,23,42,.25);z-index:-1;}
.profile-card{max-width:500px;}</style>  <script src="scripts/app.js"></script>
</head><body class="ui-page"><form id="profileForm" class="ui-card ui-fade-in" style="max-width:500px;"><div class="back-section"><a href="index.jsp" class="back-home">返回主页</a></div><h2>修改资料</h2>
<div class="form-group"><label>姓名</label><input type="text" id="name" disabled></div>
<div class="form-group"><label>学号</label><input type="text" id="stuId" disabled></div>
<div class="form-group"><label>账号</label><input type="text" id="account" disabled></div>
<div class="form-group"><label>班级</label><input type="text" id="className" disabled></div>
<div class="form-group"><label>性别</label><select id="gender"><option value="男">男</option><option value="女">女</option><option value="保密">保密</option></select></div>
<div class="form-group"><label>爱好</label><input type="text" id="hobby"></div>
<div class="form-group"><label>电话</label><input type="text" id="phone"></div>
<button type="submit">保存修改</button></form>
<script>
const base=window.location.pathname.substring(0,window.location.pathname.indexOf('/',1));
fetch(base+'/checkLogin',{credentials:'same-origin'}).then(r=>r.json()).then(d=>{
  if(!d.loggedIn){window.location.href=base+'/login.jsp';return;}
  loadProfile();
});
function loadProfile(){
  fetch(base+'/profile').then(r=>r.json()).then(d=>{
    if(!d.success||!d.data)return;
    const u=d.data;
    document.getElementById('name').value=u.name||'';
    document.getElementById('stuId').value=u.stuId||'';
    document.getElementById('account').value=u.account||'';
    document.getElementById('className').value=u.className||'';
    document.getElementById('gender').value=u.gender||'';
    document.getElementById('hobby').value=u.hobby||'';
    document.getElementById('phone').value=u.phone||'';
  });
}
document.getElementById('profileForm').addEventListener('submit',function(e){
  e.preventDefault();
  const p=new URLSearchParams();
  p.append('gender',document.getElementById('gender').value);
  p.append('hobby',document.getElementById('hobby').value);
  p.append('phone',document.getElementById('phone').value);
  fetch(base+'/profile',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:p}).then(r=>r.json()).then(d=>{alert(d.message);});
});
</script><script>(function(){const imgs=['12.jpg','14.jpg','15.jpg','16.jpg','17.jpg','18.jpg','19.jpg','20.jpg'];const p=window.location.pathname;const b=p.substring(0,p.indexOf('/',1)===-1?0:p.indexOf('/',1));document.body.style.backgroundImage="url('"+b+"/img/"+imgs[Math.floor(Math.random()*imgs.length)]+"')";})();
</script></body></html>
