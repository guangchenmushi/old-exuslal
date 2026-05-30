<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>主页 - Unihub</title>
  <link rel="stylesheet" href="styles/ui.css">
  <style>
    body {
      background-image: url('img/11.jpg');
      background-size: cover;
      background-position: center;
      background-attachment: fixed;
      position: relative;
    }
    body::before {
      content: '';
      position: fixed;
      inset: 0;
      background: rgba(15, 23, 42, 0.25);
      z-index: -1;
    }
    .page {
      width: min(100%, 1100px);
      margin: 0 auto;
      padding: 24px 18px 36px;
      display: flex;
      flex-direction: column;
      gap: 20px;
      min-height: 100vh;
    }
    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 16px;
      padding: 16px 20px;
      background: rgba(255,255,255,0.60);
      border: 1px solid var(--border);
      border-radius: 16px;
      box-shadow: var(--shadow);
    }
    .brand {
      display: flex;
      align-items: center;
      gap: 12px;
      font-weight: 700;
      letter-spacing: 1px;
    }
    .brand-mark {
      width: 36px;
      height: 36px;
      border-radius: 10px;
      background: var(--brand-gradient);
      display: grid;
      place-items: center;
      color: #fff;
      font-size: 18px;
    }
    .nav {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      justify-content: center;
      flex: 1;
    }
    .nav a {
      padding: 6px 14px;
      border-radius: 999px;
      color: var(--text-secondary);
      background: rgba(248,250,252,0.60);
      border: 1px solid #edf2f7;
      transition: all 0.2s ease;
      font-size: 13px;
      font-weight: 500;
      text-decoration: none;
    }
    .nav a:hover {
      color: var(--brand);
      border-color: var(--brand-border);
      background: var(--brand-light);
    }
    .logout-btn {
      padding: 8px 14px;
      border-radius: 10px;
      background: var(--danger-light);
      color: var(--danger);
      font-weight: 600;
      cursor: pointer;
      transition: all var(--transition);
      border: none;
      font-size: 13px;
      white-space: nowrap;
    }
    .logout-btn:hover {
      background: var(--danger);
      color: #fff;
    }
    .role-hidden {
      display: none !important;
    }
    .hero {
      display: grid;
      grid-template-columns: 1.8fr 1.2fr;
      gap: 20px;
      min-height: 40vh;
    }
    .hero-text {
      background: rgba(255,255,255,0.60);
      backdrop-filter: blur(10px);
      border: 1px solid var(--border);
      border-radius: 18px;
      padding: 24px;
      box-shadow: var(--shadow);
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .hero-text p {
      color: var(--text-secondary);
      line-height: 1.7;
    }
    .avatar-container {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 12px;
    }
    .avatar-img {
      width: 72px;
      height: 72px;
      border-radius: 50%;
      border: 3px solid #fff;
      box-shadow: 0 4px 10px rgba(0,0,0,0.1);
      object-fit: cover;
      background: #e2e8f0;
      cursor: pointer;
      transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
    }
    .avatar-img:hover {
      transform: scale(1.15) rotate(5deg);
      box-shadow: 0 8px 20px rgba(0,0,0,0.2);
    }
    .hero-actions {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }
    .hero-card {
      background: rgba(255,255,255,0.60);
      backdrop-filter: blur(10px);
      border: 1px solid var(--border);
      border-radius: 18px;
      padding: 24px;
      box-shadow: var(--shadow);
      min-height: 40vh;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
    }
    .poem {
      color: var(--text-secondary);
      line-height: 1.9;
      font-size: 14px;
      text-align: center;
    }
    .footer {
      background: rgba(255,255,255,0.60);
      backdrop-filter: blur(10px);
      border: 1px solid var(--border);
      border-radius: 16px;
      padding: 16px 18px;
      color: var(--text-secondary);
      box-shadow: var(--shadow);
      text-align: center;
      margin-top: auto;
    }
    .footer a {
      color: var(--brand);
      margin: 0 6px;
      text-decoration: none;
    }
    /* 深色模式适配 */
    body.dark-mode .topbar,
    body.dark-mode .hero-text,
    body.dark-mode .hero-card,
    body.dark-mode .footer,
    body.dark-mode .nav a {
      background: rgba(30,41,59,0.80) !important;
    }
    body.dark-mode .nav a {
      border-color: #334155 !important;
      color: #94a3b8 !important;
    }
    body.dark-mode .nav a:hover {
      color: #e2e8f0 !important;
      background: #1e293b !important;
    }
    @media (max-width: 900px) {
      .hero { grid-template-columns: 1fr; min-height: auto; }
      .topbar { flex-direction: column; align-items: stretch; }
    }
  </style>
  <script src="scripts/app.js"></script>
</head>
<body>
<div class="page">
  <header class="topbar">
    <div class="brand">
      <span class="brand-mark">E</span>
      <span>UniHub</span>
    </div>
    <nav class="nav">
      <!-- 所有导航链接均添加了合适的角色类，未加任何类的链接（如修改密码）将对所有人可见 -->
      <a href="dashboard.jsp" class="nav-link nav-admin">数据统计</a>
      <a href="change-password.jsp" class="nav-link">修改密码</a>
      <a href="profile.jsp" class="nav-link nav-student">修改资料</a>
      <a href="delete-student.jsp" class="nav-link nav-admin">删除学生</a>
      <a href="add-student.jsp" class="nav-link nav-admin">添加学生</a>
      <a href="query-student.jsp" class="nav-link nav-admin nav-teacher">查询学生</a>
      <a href="class-manage.jsp" class="nav-link nav-admin">班级管理</a>
      <a href="semester.jsp" class="nav-link nav-admin">学期管理</a>
      <a href="create-exam.jsp" class="nav-link nav-admin nav-teacher">创建考试</a>
      <a href="grade-entry.jsp" class="nav-link nav-admin nav-teacher">录入成绩</a>
      <a href="grade-query.jsp" class="nav-link nav-admin nav-teacher">成绩查询</a>
      <a href="attendance.jsp" class="nav-link nav-admin nav-teacher">考勤管理</a>
      <a href="homework.jsp" class="nav-link nav-admin nav-teacher nav-student">作业管理</a>
      <a href="announcement.jsp" class="nav-link nav-admin nav-teacher nav-student">公告</a>
      <a href="audit-log.jsp" class="nav-link nav-admin">审计日志</a>
      <a href="login-log.jsp" class="nav-link nav-admin">登录日志</a>
      <a href="teacher-schedule.jsp" class="nav-link nav-admin nav-teacher">教师课表</a>
      <a href="course-table.jsp" class="nav-link nav-student">课程表</a>
      <a href="grade-trend.jsp" class="nav-link nav-admin nav-teacher">成绩趋势</a>
      <a href="my-grades.jsp" class="nav-link nav-student">我的成绩</a>
      <!-- 深色模式切换按钮，不再使用 nav-link 类，避免权限控制影响 -->
      <a href="#" class="nav-link" id="darkModeToggle" style="cursor:pointer;">深色模式</a>
    </nav>
    <button class="logout-btn" id="logoutBtn">退出登录</button>
  </header>

  <main class="hero">
    <div class="hero-text">
      <div class="avatar-container">
        <img src="img/default-avatar.png" alt="用户头像" class="avatar-img" id="userAvatar" title="点击更换头像">
        <h1 id="welcomeUser">欢迎光临</h1>
      </div>
      <p>贯穿学生全生命周期的数智化管理生态。聚合全场景数据异动与无缝检索，内置全链路安全校验，让校园管理更敏捷、数据资产更安心。</p>
      <div class="hero-actions">
        <!-- 操作按钮也添加了合适的角色类 -->
        <a class="btn primary nav-admin" href="add-student.jsp">添加学生</a>
        <a class="btn ghost nav-admin nav-teacher" href="query-student.jsp">查询学生</a>
        <a class="btn ghost nav-admin nav-teacher" href="teacher-schedule.jsp">教师课表</a>
        <a class="btn ghost nav-admin nav-teacher" href="grade-query.jsp">成绩查询</a>
        <a class="btn ghost nav-student" href="course-table.jsp">课程表</a>
        <a class="btn ghost nav-student" href="course-select.jsp">选课</a>
      </div>
    </div>
    <div class="hero-card">
      <div class="poem" id="poemContainer">
        <!-- 动态加载诗歌 -->
      </div>
    </div>
  </main>

  <footer class="footer">
    <a href="#" class="footer-link">联系我们</a>|
    <a href="#" class="footer-link">投诉建议</a>|
    <a href="#" class="footer-link">邮箱地址</a>|
    <a href="#" class="footer-link">客服电话</a>
    <div style="margin-top: 8px;">opyright © 2026 Exuslal Studio. All Rights Reserved.</div>
  </footer>

  <!-- 通用提示弹窗（原维护弹窗，已修正文案） -->
  <div class="modal" id="maintenanceModal" aria-hidden="true">
    <div class="modal-overlay" data-close="true"></div>
    <div class="modal-card" role="dialog" aria-modal="true" aria-labelledby="modalTitle">
      <div class="modal-header">
        <span class="modal-icon">!</span>
        <h3 id="modalTitle">提示</h3>
      </div>
      <p class="modal-body">功能开发中，敬请期待。</p>
      <div class="modal-actions" style="display: flex; justify-content: flex-end;">
        <button type="button" class="modal-btn" id="modalCloseBtn">确定</button>
      </div>
    </div>
  </div>

  <!-- 退出登录确认弹窗 -->
  <div class="ui-modal" id="logoutModal" aria-hidden="true">
    <div class="ui-modal-overlay" data-close="true"></div>
    <div class="ui-modal-card" role="dialog" aria-modal="true" aria-labelledby="logoutModalTitle">
      <div class="ui-modal-title" id="logoutModalTitle">退出登录</div>
      <div class="ui-modal-text">确定要退出登录吗？</div>
      <div style="display: flex; gap: 12px; justify-content: center; margin-top: 15px;">
        <button type="button" class="ui-modal-btn" id="logoutModalBtn" style="flex: 1;">确定</button>
        <button type="button" class="ui-modal-btn" id="logoutCancelBtn" style="flex: 1; background: #e5e7eb; color: #374151;">取消</button>
      </div>
    </div>
  </div>
</div>

<script>
  (function() {
    // ========== 基础路径处理 ==========
    function getContextPath() {
      const path = window.location.pathname;
      const secondSlash = path.indexOf('/', 1);
      return secondSlash === -1 ? '' : path.substring(0, secondSlash);
    }
    const basePath = getContextPath();

    // 规范化路径拼接，避免双斜杠
    function joinPath(base, relative) {
      if (!relative) return base || '';
      if (base.endsWith('/') && relative.startsWith('/')) {
        return base + relative.slice(1);
      }
      if (!base.endsWith('/') && !relative.startsWith('/')) {
        return base + '/' + relative;
      }
      return base + relative;
    }

    // 为所有导航链接和按钮修正 href（考虑上下文路径）
    document.querySelectorAll('.nav-link[href], .hero-actions a[href]').forEach(link => {
      const href = link.getAttribute('href');
      if (href && !href.startsWith('#') && !href.startsWith('http')) {
        link.href = joinPath(basePath, href.replace(/^\//, ''));
      }
    });

    // ========== 诗歌随机展示 ==========
    const poems = [
      { text: "长风破浪会有时，直挂云帆济沧海。", author: "李白", title: "行路难" },
      { text: "大鹏一日同风起，扶摇直上九万里。", author: "李白", title: "上李邕" },
      { text: "天生我材必有用，千金散尽还复来。", author: "李白", title: "将进酒" },
      { text: "俱怀逸兴壮思飞，欲上青天揽明月。", author: "李白", title: "宣州谢朓楼饯别校书叔云" },
      { text: "会当凌绝顶，一览众山小。", author: "杜甫", title: "望岳" },
      { text: "黄沙百战穿金甲，不破楼兰终不还。", author: "王昌龄", title: "从军行" },
      { text: "男儿何不带吴钩，收取关山五十州。", author: "李贺", title: "南园十三首" },
      { text: "乘风好去，长空万里，直下看山河。", author: "辛弃疾", title: "太常引" },
      { text: "醉里挑灯看剑，梦回吹角连营。", author: "辛弃疾", title: "破阵子" },
      { text: "少年负壮气，奋烈自有时。", author: "李白", title: "少年行" },
      { text: "会挽雕弓如满月，西北望，射天狼。", author: "苏轼", title: "江城子·密州出猎" },
      { text: "老夫聊发少年狂，左牵黄，右擎苍。", author: "苏轼", title: "江城子·密州出猎" },
      { text: "愿将腰下剑，直为斩楼兰。", author: "李白", title: "塞下曲" },
      { text: "壮心未与年俱老，死去犹能作鬼雄。", author: "陆游", title: "书愤" },
      { text: "千磨万击还坚劲，任尔东西南北风。", author: "郑燮", title: "竹石" },
      { text: "一身报国有万死，双鬓向人无再青。", author: "陆游", title: "夜泊水村" },
      { text: "生当作人杰，死亦为鬼雄。", author: "李清照", title: "夏日绝句" },
      { text: "休言女子非英物，夜夜龙泉壁上鸣。", author: "秋瑾", title: "鹧鸪天" },
      { text: "路漫漫其修远兮，吾将上下而求索。", author: "屈原", title: "离骚" },
      { text: "大江东去，浪淘尽，千古风流人物。", author: "苏轼", title: "念奴娇·赤壁怀古" },
      { text: "男儿西北有神州，莫滴水西桥畔泪。", author: "刘克庄", title: "玉楼春" },
      { text: "报国星辰浮广岸，横戈天地展愁眉。", author: "黄遵宪", title: "塞下曲" },
      { text: "三十功名尘与土，八千里路云和月。", author: "岳飞", title: "满江红" },
      { text: "苟利国家生死以，岂因祸福避趋之。", author: "林则徐", title: "赴戍登程口占示家人" },
      { text: "我劝天公重抖擞，不拘一格降人材。", author: "龚自珍", title: "己亥杂诗" },
      { text: "拼将十万头颅血，须把乾坤力挽回。", author: "秋瑾", title: "黄海舟中日人索句并见日俄战争地图" },
      { text: "挽弓当挽强，用箭当用长。", author: "杜甫", title: "前出塞之六" },
      { text: "男儿本自重横行，天子非常赐颜色。", author: "高适", title: "燕歌行" },
      { text: "黄河落天走东海，万里写入胸怀间。", author: "李白", title: "赠裴十四" },
      { text: "新竹高于旧竹枝，全凭老干为扶持。", author: "郑燮", title: "新竹" },
      { text: "读书不觉已春深，一寸光阴一寸金。", author: "王贞白", title: "白鹿洞二首" },
      { text: "粉骨碎身浑不怕，要留清白在人间。", author: "于谦", title: "石灰吟" },
      { text: "千锤万凿出深山，烈火焚烧若等闲。", author: "于谦", title: "石灰吟" },
      { text: "臣心一片磁针石，不指南方不肯休。", author: "文天祥", title: "扬子江" },
      { text: "人生自古谁无死？留取丹心照汗青。", author: "文天祥", title: "过零丁洋" },
      { text: "但使龙城飞将在，不教胡马度阴山。", author: "王昌龄", title: "出塞" },
      { text: "三更灯火五更鸡，正是男儿读书时。", author: "颜真卿", title: "劝学" },
      { text: "操吴戈兮被犀甲，车错毂兮短兵接。", author: "屈原", title: "九歌·国殇" },
      { text: "老骥伏枥，志在千里。烈士暮年，壮心不已。", author: "曹操", title: "龟虽寿" },
      { text: "驾六龙，乘风而行。行四海，路下之八邦。", author: "曹操", title: "气出唱" },
      { text: "莫等闲，白了少年头，空悲切！", author: "岳飞", title: "满江红" },
      { text: "壮志饥餐胡虏肉，笑谈渴饮匈奴血。", author: "岳飞", title: "满江红" },
      { text: "待从头、收拾旧山河，朝天阙。", author: "岳飞", title: "满江红" },
      { text: "落红不是无情物，化作春泥更护花。", author: "龚自珍", title: "己亥杂诗" },
      { text: "雄关漫道真如铁，而今迈步从头越。", author: "毛泽东", title: "忆秦娥·娄山关" },
      { text: "红军不怕远征难，万水千山只等闲。", author: "毛泽东", title: "七律·长征" },
      { text: "为有牺牲多壮志，敢教日月换新天。", author: "毛泽东", title: "七律·到韶山" },
      { text: "数风流人物，还看今朝。", author: "毛泽东", title: "沁园春·雪" },
      { text: "自信人生二百年，会当水击三千里。", author: "毛泽东", title: "七古·残句" },
      { text: "天若有情天亦老，人间正道是沧桑。", author: "毛泽东", title: "七律·人民解放军占领南京" },
      { text: "一点浩然气，千里快哉风。", author: "苏轼", title: "水调歌头·黄州快哉亭赠张偓佺" },
      { text: "生事且弥漫，愿为持竿叟", author: "孟浩然", title: "万山潭作" },
      { text: "不要人夸好颜色，只留清气满乾坤。", author: "王冕", title: "墨梅" },
      { text: "笔落惊风雨，诗成泣鬼神。", author: "杜甫", title: "寄李十二白二十韵" },
      { text: "尔曹身与名俱灭，不废江河万古流。", author: "杜甫", title: "戏为六绝句" },
      { text: "穷且益坚，不坠青云之志。", author: "王勃", title: "滕王阁序" },
      { text: "老当益壮，宁移白首之心？", author: "王勃", title: "滕王阁序" },
      { text: "海阔凭鱼跃，天高任鸟飞。", author: "阮阅", title: "诗话总龟" },
      { text: "山当绝顶我为峰，海到无边天作岸。", author: "林则徐", title: "出老" }
    ];

    // 使用 sessionStorage 存储索引，但改为真正的随机初始化
    let poemIndex = sessionStorage.getItem('poemIndex');
    if (poemIndex === null) {
      poemIndex = Math.floor(Math.random() * poems.length);
    } else {
      poemIndex = (parseInt(poemIndex) + 1) % poems.length;
    }
    sessionStorage.setItem('poemIndex', poemIndex);

    const randomPoem = poems[poemIndex];
    const poemContainer = document.getElementById('poemContainer');
    if (poemContainer) {
      poemContainer.innerHTML = `
        <div style="font-size: 16.5px; font-weight: bold; color: var(--text);">${randomPoem.text}</div>
        <div style="font-size: 13.5px; color: var(--muted); margin-top: 14px;">${randomPoem.author} · ${randomPoem.title}</div>
      `;
    }

    // ========== 登录状态检查 ==========
    fetch(joinPath(basePath, '/checkLogin'), { credentials: 'same-origin' })
      .then(response => {
        if (!response.ok) {
          throw new Error('服务器错误');
        }
        return response.json();
      })
      .then(data => {
        if (!data.loggedIn) {
          window.location.href = joinPath(basePath, '/login.jsp');
          return;
        }
        document.getElementById('welcomeUser').textContent = `欢迎，${data.user}`;
        // 设置头像
        if (data.avatar) {
          setAvatarWithFallback(joinPath(basePath, data.avatar));
        }
        // 应用角色权限
        applyRolePermissions(data.role || 'student');
      })
      .catch(error => {
        console.error('登录状态检查失败', error);
        window.location.href = joinPath(basePath, '/login.jsp');
      });

    // 头像加载兜底处理（使用 onerror 属性，并在每次设置 src 时重新绑定）
    function setAvatarWithFallback(url) {
      const avatarImg = document.getElementById('userAvatar');
      // 先清除之前的 onerror 处理
      avatarImg.onerror = null;
      avatarImg.src = url;
      avatarImg.onerror = function() {
        this.onerror = null; // 防止循环
        this.src = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mO8Vw8AAkEBX67Yv8YAAAAASUVORK5CYII=';
        this.style.backgroundColor = '#e2e8f0';
      };
    }

    // ========== 头像上传功能 ==========
    const fileInput = document.createElement('input');
    fileInput.type = 'file';
    fileInput.accept = 'image/*';
    fileInput.style.display = 'none';
    document.body.appendChild(fileInput);

    document.getElementById('userAvatar').addEventListener('click', () => {
      fileInput.click();
    });

    fileInput.addEventListener('change', () => {
      if (fileInput.files.length === 0) return;
      const file = fileInput.files[0];

      // 简单前端校验：限制文件类型和大小（最大5MB）
      const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
      if (!allowedTypes.includes(file.type)) {
        alert('仅支持 JPG、PNG、GIF、WebP 格式的图片');
        fileInput.value = '';
        return;
      }
      if (file.size > 5 * 1024 * 1024) {
        alert('图片大小不能超过 5MB');
        fileInput.value = '';
        return;
      }

      const formData = new FormData();
      formData.append('avatar', file);

      fetch(joinPath(basePath, '/uploadAvatar'), {
        method: 'POST',
        body: formData
      })
        .then(res => {
          if (!res.ok) throw new Error('上传失败');
          return res.json();
        })
        .then(data => {
          if (data.success) {
            // 刷新头像（添加时间戳避免缓存）
            const newAvatarUrl = joinPath(basePath, data.avatarUrl) + '?t=' + new Date().getTime();
            setAvatarWithFallback(newAvatarUrl);
          } else {
            alert('上传失败: ' + (data.message || '未知错误'));
          }
        })
        .catch(err => {
          console.error(err);
          alert('上传头像时发生错误，请稍后重试');
        })
        .finally(() => {
          fileInput.value = ''; // 清空 input，以便重新选择同一文件
        });
    });

    // ========== 模态框控制 ==========
    const maintenanceModal = document.getElementById('maintenanceModal');
    const logoutModal = document.getElementById('logoutModal');

    function openModal(m) {
      m.classList.add('show');
      m.setAttribute('aria-hidden', 'false'); // 修正：打开时无障碍属性为 false
    }
    function closeModal(m) {
      m.classList.remove('show');
      m.setAttribute('aria-hidden', 'true'); // 修正：关闭时为 true
    }

    // 为所有带有 data-role-link 属性的元素绑定点击事件（演示用途）
    document.querySelectorAll('[data-role-link]').forEach(link => {
      link.addEventListener('click', (e) => {
        e.preventDefault();
        const label = link.textContent.trim();
        const modalBody = maintenanceModal.querySelector('.modal-body');
        if (modalBody) {
          modalBody.textContent = `${label} 功能开发中，敬请期待。`;
        }
        openModal(maintenanceModal);
      });
    });

    // 页脚链接点击显示提示
    document.querySelectorAll('.footer-link').forEach(link => {
      link.addEventListener('click', (e) => {
        e.preventDefault();
        const modalBody = maintenanceModal.querySelector('.modal-body');
        if (modalBody) {
          modalBody.textContent = '功能开发中，敬请期待。';
        }
        openModal(maintenanceModal);
      });
    });

    // 退出登录按钮
    document.getElementById('logoutBtn').addEventListener('click', (e) => {
      e.preventDefault();
      openModal(logoutModal);
    });

    // 提示弹窗的关闭按钮
    document.getElementById('modalCloseBtn').addEventListener('click', () => closeModal(maintenanceModal));
    // 退出弹窗的取消按钮
    document.getElementById('logoutCancelBtn').addEventListener('click', () => closeModal(logoutModal));
    // 退出弹窗的确认按钮
    document.getElementById('logoutModalBtn').addEventListener('click', () => {
      window.location.href = joinPath(basePath, '/logout');
    });

    // 点击遮罩层关闭弹窗
    [maintenanceModal, logoutModal].forEach(m => {
      m.addEventListener('click', (e) => {
        if (e.target.getAttribute('data-close') === 'true') {
          closeModal(m);
        }
      });
    });

    // ESC 键关闭弹窗
    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        closeModal(maintenanceModal);
        closeModal(logoutModal);
      }
    });

    // ========== 深色模式切换 ==========
    const darkModeToggle = document.getElementById('darkModeToggle');
    function updateDarkModeUI() {
      const isDark = document.body.classList.contains('dark-mode');
      darkModeToggle.textContent = isDark ? '浅色模式' : '深色模式';
    }
    // 初始化
    if (localStorage.getItem('darkMode') === 'true') {
      document.body.classList.add('dark-mode');
    }
    updateDarkModeUI();

    darkModeToggle.addEventListener('click', (e) => {
      e.preventDefault();
      document.body.classList.toggle('dark-mode');
      localStorage.setItem('darkMode', document.body.classList.contains('dark-mode'));
      updateDarkModeUI();
    });

  })();

  // ========== 角色权限控制函数 ==========
  function applyRolePermissions(role) {
    const lowerRole = (role || '').toLowerCase();
    const isAdmin = lowerRole === 'admin';
    const isTeacher = lowerRole === 'teacher';
    const isStudent = lowerRole === 'student';

    // 先隐藏所有带角色类的链接/按钮
    document.querySelectorAll('.nav-link, .btn').forEach(el => {
      // 仅处理具有 nav-admin、nav-teacher、nav-student 类名的元素
      if (el.classList.contains('nav-admin') ||
          el.classList.contains('nav-teacher') ||
          el.classList.contains('nav-student')) {
        el.classList.add('role-hidden');
      }
    });

    // 显示对应角色的元素
    function showElements(selector) {
      document.querySelectorAll(selector).forEach(el => el.classList.remove('role-hidden'));
    }

    if (isAdmin) {
      showElements('.nav-admin');
      // 管理员也能看教师专属链接（因为部分链接已同时有 nav-admin nav-teacher 类，但单独 nav-teacher 的也需要显示）
      showElements('.nav-teacher');
    } else if (isTeacher) {
      showElements('.nav-teacher');
    } else if (isStudent) {
      showElements('.nav-student');
    }
    // 注意：没有角色类名的元素（如修改密码）始终保持可见，不需处理
  }
</script>
</body>
</html>