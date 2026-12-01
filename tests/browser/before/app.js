(function () {
  'use strict';

  /* لایهٔ خطاها: هر شکست قابل شناسایی است و صفحه خالی نمیماند. */
  var ErrorHandler = {
    errors: [],
    capture: function (e) {
      try { this.errors.push(String(e && e.message ? e.message : e)); } catch (x) {}
      try { if (window.HamrahBridge && window.HamrahBridge.reportError) window.HamrahBridge.reportError(String(e)); } catch (x) {}
    }
  };

  /* خواندن داده فقط از رابط محدود Java —Without دسترسی مستقیم به SQLite. */
  var Bridge = {
    scene: 'dashboard', data: {title: 'همراه من', progress: 0, items: []},
    reduced: false, power: false, dark: true,
    read: function () {
      try {
        var q = (typeof location !== 'undefined' && location.search) ? location.search : '';
        var m = /scene=([a-z]+)/.exec(q);
        if (m) this.scene = m[1];
        var b = window.HamrahBridge;
        if (b) {
          var raw = b.getData && b.getData();
          if (raw) this.data = JSON.parse(raw);
          this.reduced = !!(b.reducedMotion && b.reducedMotion());
          this.power = !!(b.powerSave && b.powerSave());
          this.dark = !(b.lightTheme && b.lightTheme());
        }
      } catch (e) { ErrorHandler.capture(e); }
    }
  };

  var ThemeController = {
    get: function () {
      return Bridge.dark
        ? {bg1:'#12213D', bg2:'#1B3A6B', text:'#F0F5FD', muted:'#A8B8D2',
           accent:'#5B8DFF', good:'#2BC79F', track:'rgba(255,255,255,.16)', image:'hero_dawn.webp'}
        : {bg1:'#E8F0FF', bg2:'#F7FAFF', text:'#101B30', muted:'#5F7089',
           accent:'#2E6BFF', good:'#0E9F7B', track:'rgba(30,79,209,.15)', image:'hero_dawn.webp'};
    }
  };

  /* بارگذاری داراییهای محلی — کش شده وWithout درخواست شبکهای. */
  var AssetManager = {
    cache: {},
    load: function (names, done) {
      var left = names.length, self = this;
      if (typeof Image === 'undefined' || !left) { done(); return; }
      names.forEach(function (n) {
        var im = new Image();
        im.onload = function () { self.cache[n] = im; if (--left === 0) done(); };
        im.onerror = function () { ErrorHandler.capture('asset ' + n); if (--left === 0) done(); };
        im.src = n;
      });
    }
  };

  /* کنترل حرکت: کاهش حرکت، حالت کممصرف و توقف در پسزمینه. */
  var MotionController = {
    raf: 0, t: 0, enabled: false,
    init: function () { this.enabled = !Bridge.reduced && !Bridge.power; },
    start: function (draw) {
      var self = this;
      if (!this.enabled) { draw(0); return; }
      var loop = function () {
        if (typeof document !== 'undefined' && document.hidden) { self.raf = 0; return; }
        self.t++; draw(self.t);
        self.raf = (typeof requestAnimationFrame !== 'undefined') ? requestAnimationFrame(loop) : 0;
      };
      loop();
    },
    stop: function () {
      if (this.raf && typeof cancelAnimationFrame !== 'undefined') cancelAnimationFrame(this.raf);
      this.raf = 0;
    },
    refresh: function () { this.stop(); Bridge.read(); this.init(); }
  };

  var CanvasRenderer = {
    ctx: null, c: null,
    init: function (canvas) {
      this.c = canvas;
      this.ctx = canvas.getContext('2d');
      this.resize();
    },
    resize: function () {
      if (!this.c || !this.ctx) return;
      var dpr = (typeof devicePixelRatio !== 'undefined') ? Math.min(devicePixelRatio, 2) : 1;
      var w = this.c.clientWidth || 360, h = this.c.clientHeight || 160;
      this.c.width = w * dpr; this.c.height = h * dpr;
      this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      this.w = w; this.h = h;
    },
    gradient: function (a, b) {
      var g = this.ctx.createLinearGradient(0, 0, this.w, this.h);
      g.addColorStop(0, a); g.addColorStop(1, b); return g;
    },
    image: function (name, alpha) {
      var im = AssetManager.cache[name];
      if (!im) return false;
      this.ctx.save(); this.ctx.globalAlpha = alpha == null ? 0.35 : alpha;
      this.ctx.drawImage(im, 0, 0, this.w, this.h); this.ctx.restore(); return true;
    },
    text: function (s, x, y, size, weight) {
      this.ctx.fillStyle = ThemeController.get().text;
      this.ctx.font = (weight || '400') + ' ' + size + 'px NotoNaskh, Tahoma, sans-serif';
      this.ctx.textAlign = 'center'; this.ctx.fillText(String(s), x, y);
    }
  };

  /* رندرر صحنهها — هر صحنه فقط از دادهٔ واقعی Bridge تغذیه میشود. */
  var Scenes = {
    dashboard: function (t) {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      r.image(th.image, 0.30);
      var p = Bridge.data.progress || 0, cx = r.w / 2, cy = r.h / 2, rad = Math.min(r.w, r.h) * 0.27;
      x.lineWidth = 8; x.lineCap = 'round'; x.strokeStyle = th.track;
      x.beginPath(); x.arc(cx, cy, rad, 0, Math.PI * 2); x.stroke();
      x.strokeStyle = th.accent;
      x.beginPath(); x.arc(cx, cy, rad, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * p / 100); x.stroke();
      r.text(p + '%', cx, cy + 8, 26, '700');
      if (MotionController.enabled) {
        x.fillStyle = th.muted; x.globalAlpha = 0.12;
        var dx = ((t * 0.4) % (r.w + 120)) - 60;
        x.beginPath(); x.arc(dx, r.h * 0.32, 26, 0, Math.PI * 2); x.fill(); x.globalAlpha = 1;
      }
    },
    habits: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      r.image('habit_garden.webp', 0.32);
      var items = Bridge.data.items || [];
      for (var i = 0; i < items.length; i++) {
        var px = r.w * (i + 1) / (items.length + 1), grow = Math.min(1, (items[i].streak || 0) / 14);
        x.strokeStyle = th.good; x.lineWidth = 3;
        x.beginPath(); x.moveTo(px, r.h); x.lineTo(px, r.h - 24 - grow * 50); x.stroke();
        x.fillStyle = items[i].doneToday ? th.good : th.track;
        for (var j = 0; j < 3; j++) {
          if (x.ellipse) { x.beginPath(); x.ellipse(px + (j % 2 ? 11 : -11), r.h - 26 - j * 18, 10, 6, 0.5, 0, Math.PI * 2); x.fill(); }
          else { x.beginPath(); x.arc(px + (j % 2 ? 11 : -11), r.h - 26 - j * 18, 7, 0, Math.PI * 2); x.fill(); }
        }
      }
    },
    goals: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      r.image('goal_path.webp', 0.34);
      var items = Bridge.data.items || [];
      for (var i = 0; i < Math.min(4, items.length); i++) {
        var p = (items[i].progress || 0) / 100, px = r.w * (0.18 + i * 0.22), py = r.h * (0.78 - p * 0.36);
        x.fillStyle = th.accent; x.beginPath(); x.arc(px, py, 7, 0, Math.PI * 2); x.fill();
      }
    },
    focus: function (t) {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      r.image('focus_sea.webp', 0.36);
      x.strokeStyle = th.accent; x.lineWidth = 2;
      for (var k = 0; k < 3; k++) {
        x.beginPath();
        for (var px = 0; px <= r.w; px += 8) {
          var py = r.h * 0.55 + Math.sin(px / 38 + t / 40 + k) * (8 + k * 6);
          if (px === 0) x.moveTo(px, py); else x.lineTo(px, py);
        }
        x.stroke();
      }
    },
    review: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      var items = Bridge.data.items || [], n = items.length || 1;
      for (var i = 0; i < n; i++) {
        var bh = Math.max(2, (items[i].value || 0) * r.h * 0.5 / 10);
        x.fillStyle = th.accent; x.fillRect(r.w * (i + 0.5) / n - 6, r.h * 0.82 - bh, 12, bh);
      }
    },
    map: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      x.fillStyle = r.gradient(th.bg1, th.bg2); x.fillRect(0, 0, r.w, r.h);
      var items = Bridge.data.items || [], n = items.length || 1;
      for (var i = 0; i < n; i++) {
        var a = i / n * Math.PI * 2, px = r.w / 2 + Math.cos(a) * r.w * 0.25,
            py = r.h / 2 + Math.sin(a) * r.h * 0.26;
        x.fillStyle = th.accent; x.globalAlpha = 0.25;
        x.beginPath(); x.arc(px, py, 20, 0, Math.PI * 2); x.fill(); x.globalAlpha = 1;
        r.text(String(items[i].count || 0), px, py + 4, 12, '400');
      }
    }
  };

  var SceneManager = {
    current: 'dashboard',
    set: function (name) { if (Scenes[name]) this.current = name; },
    render: function (t) {
      try { Scenes[this.current](t || 0); }
      catch (e) { ErrorHandler.capture(e); Fallback.show(e); }
    }
  };

  var Fallback = {
    shown: false,
    show: function (reason) {
      if (this.shown) return;
      this.shown = true;
      var el = document.getElementById('label');
      if (el) el.textContent = 'نمایش سادهٔ همراه من';
    }
  };

  var PerformanceController = {
    refresh: function (scene) {
      Bridge.read();
      if (scene) SceneManager.set(scene);
      MotionController.refresh();
      MotionController.start(function (t) { SceneManager.render(t); });
      if (!MotionController.enabled) SceneManager.render(0);
      SceneManager.set(scene);
      SceneManager.render(0);
    }
  };

  function boot() {
    try {
      var canvas = document.getElementById('scene');
      if (!canvas || !canvas.getContext) { Fallback.show('no canvas'); return; }
      CanvasRenderer.init(canvas);
      Bridge.read();
      SceneManager.set(Bridge.scene);
      var label = document.getElementById('label');
      if (label) label.textContent = Bridge.data.title || 'همراه من';
      AssetManager.load(['hero_dawn.webp', 'habit_garden.webp', 'goal_path.webp', 'focus_sea.webp'], function () {
        PerformanceController.refresh(Bridge.scene);
      });
      if (typeof window !== 'undefined') {
        window.addEventListener('resize', function () { CanvasRenderer.resize(); SceneManager.render(0); });
        document.addEventListener('visibilitychange', function () {
          if (document.hidden) MotionController.stop(); else PerformanceController.refresh(Bridge.scene);
        });
      }
    } catch (e) { ErrorHandler.capture(e); Fallback.show(e); }
  }

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = {Bridge:Bridge, SceneManager:SceneManager, Scenes:Scenes,
      MotionController:MotionController, AssetManager:AssetManager,
      ThemeController:ThemeController, CanvasRenderer:CanvasRenderer,
      ErrorHandler:ErrorHandler, Fallback:Fallback, boot:boot};
  }
  boot();
})();
