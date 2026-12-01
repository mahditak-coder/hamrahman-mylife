(function () {
  var canvas = document.getElementById('scene');
  var ctx = canvas.getContext('2d');
  var label = document.getElementById('label');
  var scene = 'dashboard';
  var data = { title: 'همراه من', progress: 0, items: [] };
  var reduced = false, power = false, dark = true;
  var t = 0, raf = 0;

  try {
    var q = new URLSearchParams(location.search);
    scene = q.get('scene') || 'dashboard';
    var raw = window.HamrahBridge && window.HamrahBridge.getData();
    if (raw) data = JSON.parse(raw);
    reduced = !!(window.HamrahBridge && window.HamrahBridge.reducedMotion());
    power = !!(window.HamrahBridge && window.HamrahBridge.powerSave());
    dark = !(window.HamrahBridge && window.HamrahBridge.lightTheme());
  } catch (e) { label.textContent = 'نمایش ساده'; }

  function resize() {
    var dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = canvas.clientWidth * dpr;
    canvas.height = canvas.clientHeight * dpr;
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    draw();
  }

  function bg() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    var g = ctx.createLinearGradient(0, 0, w, h);
    if (dark) { g.addColorStop(0, '#12213D'); g.addColorStop(1, '#1B3A6B'); }
    else { g.addColorStop(0, '#E8F0FF'); g.addColorStop(1, '#F7FAFF'); }
    ctx.fillStyle = g; ctx.fillRect(0, 0, w, h);
  }

  function cloud(x, y, s, alpha) {
    ctx.save(); ctx.globalAlpha = alpha;
    ctx.fillStyle = dark ? '#8FB4EE' : '#FFFFFF';
    ctx.beginPath();
    ctx.arc(x, y, s, 0, Math.PI * 2);
    ctx.arc(x + s * .8, y + s * .15, s * .7, 0, Math.PI * 2);
    ctx.arc(x - s * .8, y + s * .2, s * .6, 0, Math.PI * 2);
    ctx.fill(); ctx.restore();
  }

  function horizon() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    ctx.fillStyle = dark ? 'rgba(10,18,36,.55)' : 'rgba(30,79,209,.10)';
    ctx.beginPath(); ctx.moveTo(0, h * .72);
    ctx.quadraticCurveTo(w * .5, h * .58, w, h * .74);
    ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath(); ctx.fill();
  }

  function drawDashboard() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg(); horizon();
    if (!reduced && !power) {
      cloud(((t * .25 + w * .2) % (w + 160)) - 80, h * .3, 30, .10);
      cloud(((t * .16 + w * .7) % (w + 200)) - 100, h * .42, 44, .07);
    } else cloud(w * .72, h * .3, 36, .08);
    var r = Math.min(w, h) * .26, cx = w * .5, cy = h * .52;
    ctx.lineWidth = 8; ctx.lineCap = 'round';
    ctx.strokeStyle = dark ? 'rgba(255,255,255,.16)' : 'rgba(30,79,209,.15)';
    ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.stroke();
    ctx.strokeStyle = '#4C8DFF';
    ctx.beginPath(); ctx.arc(cx, cy, r, -Math.PI / 2,
        -Math.PI / 2 + Math.PI * 2 * (data.progress || 0) / 100); ctx.stroke();
    ctx.fillStyle = dark ? '#EAF2FF' : '#12213D';
    ctx.textAlign = 'center'; ctx.font = 'bold 28px Tahoma';
    ctx.fillText((data.progress || 0) + '%', cx, cy + 9);
    label.textContent = data.title || '';
  }

  function drawHabits() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg();
    var items = data.items || [];
    for (var i = 0; i < items.length; i++) {
      var x = w * (i + 1) / (items.length + 1), y = h * .72;
      var grow = Math.min(1, (items[i].streak || 0) / 14);
      ctx.strokeStyle = '#2BC79F'; ctx.lineWidth = 3;
      ctx.beginPath(); ctx.moveTo(x, y); ctx.lineTo(x, y - 30 - grow * 46); ctx.stroke();
      ctx.fillStyle = items[i].doneToday ? '#2BC79F' : (dark ? '#2A3B57' : '#DCE5F2');
      for (var j = 0; j < 3; j++) {
        ctx.beginPath(); ctx.ellipse(x + (j % 2 ? 12 : -12), y - 24 - j * 20 - grow * 18,
            11, 6, j % 2 ? -.6 : .6, 0, Math.PI * 2); ctx.fill();
      }
    }
    label.textContent = 'رشد بر اساس استمرار واقعی';
  }

  function drawGoals() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg(); horizon();
    var items = data.items || [];
    for (var i = 0; i < Math.min(4, items.length); i++) {
      var p = (items[i].progress || 0) / 100;
      var x = w * (.18 + i * .22), y = h * (.72 - p * .35);
      ctx.fillStyle = dark ? '#1B3A6B' : '#D6E4FA';
      ctx.beginPath(); ctx.moveTo(x - 22, h * .78); ctx.lineTo(x + 22, h * .78);
      ctx.lineTo(x, y); ctx.closePath(); ctx.fill();
      ctx.fillStyle = '#4C8DFF';
      ctx.beginPath(); ctx.arc(x, y, 7, 0, Math.PI * 2); ctx.fill();
    }
    label.textContent = 'مسیر پیشرفت واقعی';
  }

  function drawFocus() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg();
    ctx.strokeStyle = 'rgba(76,141,255,.5)'; ctx.lineWidth = 2;
    for (var k = 0; k < 3; k++) {
      ctx.beginPath();
      for (var x = 0; x <= w; x += 8) {
        var y = h * .55 + Math.sin(x / 38 + t / 40 + k) * (10 + k * 7);
        if (x === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
      }
      ctx.stroke();
    }
    label.textContent = data.title || 'اتاق تمرکز';
  }

  function drawReview() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg();
    var items = data.items || [], n = items.length || 1;
    for (var i = 0; i < n; i++) {
      var bh = Math.max(2, (items[i].value || 0) * h * .5 / 10);
      var x = w * (i + .5) / n - 6;
      ctx.fillStyle = '#4C8DFF';
      ctx.fillRect(x, h * .8 - bh, 12, bh);
    }
    label.textContent = 'روند ثبتشده';
  }

  function drawMap() {
    var w = canvas.clientWidth, h = canvas.clientHeight;
    bg();
    var items = data.items || [], n = items.length || 1;
    for (var i = 0; i < n; i++) {
      var a = i / n * Math.PI * 2, cx = w / 2 + Math.cos(a) * w * .25,
          cy = h / 2 + Math.sin(a) * h * .26;
      ctx.fillStyle = 'rgba(76,141,255,.25)';
      ctx.beginPath(); ctx.arc(cx, cy, 20, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = dark ? '#EAF2FF' : '#12213D';
      ctx.textAlign = 'center'; ctx.font = '12px Tahoma';
      ctx.fillText(String(items[i].count || 0), cx, cy + 4);
    }
    label.textContent = 'حوزهها بر اساس دادههای ثبتشده';
  }

  function draw() {
    if (scene === 'habits') drawHabits();
    else if (scene === 'goals') drawGoals();
    else if (scene === 'focus') drawFocus();
    else if (scene === 'review') drawReview();
    else if (scene === 'map') drawMap();
    else drawDashboard();
  }

  function loop() {
    if (document.hidden) { raf = 0; return; }
    t++; draw();
    if (!reduced && !power) raf = requestAnimationFrame(loop); else raf = 0;
  }

  document.addEventListener('visibilitychange', function () {
    if (!document.hidden && !raf && !reduced && !power) loop();
  });
  window.addEventListener('resize', resize);
  resize();
  if (!reduced && !power) loop();
})();
