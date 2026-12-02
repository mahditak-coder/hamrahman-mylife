(function () {
  'use strict';

  var ErrorHandler = {
    errors: [],
    capture: function (e) {
      try { this.errors.push(String(e && e.message ? e.message : e)); } catch (x) {}
      try { if (window.HamrahBridge && window.HamrahBridge.reportError) window.HamrahBridge.reportError(String(e)); } catch (x) {}
    }
  };

  var Bridge = {
    scene: 'dashboard', data: {}, reduced: false, power: false, dark: true,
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

  // همان مقادیر DesignTokens.java (توسط tools/sync_design_tokens.py سینک میشوند)
  var TOKENS = {
    dark: {bg1:'#0B1220', bg2:'#101B2E', text:'#F0F5FD', muted:'#A8B8D2',
      accent:'#7BA5FF', good:'#48D6AC', warn:'#EDB95A', danger:'#F08297',
      track:'rgba(255,255,255,.18)'},
    light: {bg1:'#F3F6FB', bg2:'#EAF0F8', text:'#101B30', muted:'#4E6079',
      accent:'#1E4FD1', good:'#0A7D63', warn:'#9A6407', danger:'#B02B45',
      track:'rgba(30,79,209,.16)'}
  };
  var ThemeController = {
    get: function () { return Bridge.dark ? TOKENS.dark : TOKENS.light; }
  };

  var AssetManager = {
    cache: {},
    names: ['hero_dawn.webp','habit_garden.webp','goal_path.webp','focus_sea.webp',
      'inbox_clean.webp','daily_timeline.webp','energy_calm.webp','decisions_path.webp',
      'finance_chart.webp','settings_calm.webp','texture.webp',
      'hero_dawn_light.webp','habit_garden_light.webp','goal_path_light.webp','focus_sea_light.webp',
      'inbox_clean_light.webp','daily_timeline_light.webp','energy_calm_light.webp',
      'decisions_path_light.webp','finance_chart_light.webp','settings_calm_light.webp'],
    /** فقط تصاویر موردنیاز صحنهٔ فعال بارگذاری میشوند. */
    ensure: function (names, done) {
      var need = [], self = this;
      (names || []).forEach(function (n) {
        if (!self.cache[n] && self.names.indexOf(n) >= 0) need.push(n);
      });
      if (typeof Image === 'undefined' || need.length === 0) { done(); return; }
      var left = need.length;
      need.forEach(function (n) {
        var im = new Image();
        im.onload = function () { self.cache[n] = im; if (--left === 0) done(); };
        im.onerror = function () { ErrorHandler.capture('asset ' + n); if (--left === 0) done(); };
        im.src = n;
      });
    }
  };

  var MotionController = {
    raf: 0, enabled: false,
    init: function () { this.enabled = !Bridge.reduced && !Bridge.power; },
    now: function () { return Date.now() / 1000; },
    /** فقط صحنههای متحرک وارد حلقهٔ RAF میشوند؛ صحنههای ثابت یکبار رندر میشوند. */
    start: function (draw, animated) {
      var self = this;
      this.stop();
      if (!this.enabled || !animated) { draw(this.now()); return; }
      var loop = function () {
        if (typeof document !== 'undefined' && document.hidden) { self.raf = 0; return; }
        draw(self.now());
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

  var ImageRenderer = {
    draw: function (name, alpha, offset) {
      var r = CanvasRenderer;
      var key = (!Bridge.dark && AssetManager.cache[name.replace('.webp', '_light.webp')])
        ? name.replace('.webp', '_light.webp') : name;
      var im = AssetManager.cache[key];
      if (!im || !r.ctx) return false;
      r.ctx.save(); r.ctx.globalAlpha = alpha == null ? 0.32 : alpha;
      var dx = offset || 0;
      r.ctx.drawImage(im, dx, 0, r.w + Math.abs(dx), r.h);
      r.ctx.restore(); return true;
    }
  };

  var CanvasRenderer = {
    ctx: null, c: null, w: 360, h: 200,
    init: function (canvas) {
      this.c = canvas; this.ctx = canvas.getContext('2d'); this.resize();
    },
    resize: function () {
      if (!this.c || !this.ctx) return;
      var dpr = (typeof devicePixelRatio !== 'undefined') ? Math.min(devicePixelRatio, 2) : 1;
      this.w = this.c.clientWidth || 360; this.h = this.c.clientHeight || 200;
      this.c.width = this.w * dpr; this.c.height = this.h * dpr;
      this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    },
    gradient: function (a, b) {
      var g = this.ctx.createLinearGradient(0, 0, this.w, this.h);
      g.addColorStop(0, a); g.addColorStop(1, b); return g;
    },
    base: function (img, alpha) {
      var th = ThemeController.get();
      this.ctx.fillStyle = this.gradient(th.bg1, th.bg2);
      this.ctx.fillRect(0, 0, this.w, this.h);
      if (img) ImageRenderer.draw(img, alpha == null ? 0.3 : alpha);
    },
    text: function (s, x, y, size, weight, color) {
      var th = ThemeController.get();
      this.ctx.fillStyle = color || th.text;
      this.ctx.font = (weight || '400') + ' ' + size + 'px HamrahUI, Tahoma, sans-serif';
      this.ctx.textAlign = 'center';
      try { this.ctx.direction = 'rtl'; } catch (e) {}
      this.ctx.fillText(String(s), x, y);
    },
    mist: function (t, count) {
      var th = ThemeController.get(), r = this;
      r.ctx.save(); r.ctx.globalAlpha = 0.05; r.ctx.fillStyle = th.text;
      for (var i = 0; i < (count || 2); i++) {
        var x = MotionController.enabled
          ? ((t * (2.4 + i * 1.2) + i * 190) % (r.w + 240)) - 120 : r.w * (0.3 + i * 0.4);
        var y = r.h * (0.24 + i * 0.14);
        r.ctx.beginPath();
        if (r.ctx.ellipse) r.ctx.ellipse(x, y, 70 + i * 20, 16 + i * 4, 0, 0, Math.PI * 2);
        else r.ctx.arc(x, y, 30, 0, Math.PI * 2);
        r.ctx.fill();
      }
      r.ctx.restore();
    }
  };

  /* Scenes: تصویر هنری اصل است؛ Canvas فقط نور، مه و حرکت طبیعی را تکمیل میکند. */
  var Scenes = {
    calm: function (t) {
      var r = CanvasRenderer;
      r.base(null); r.mist(t, 2);
    },
    hero: function (t) {
      var r = CanvasRenderer;
      r.base(null); r.mist(t, 3);
    },
    dashboard: function (t) {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('hero_dawn.webp', 0.62); r.mist(t, 2);
      var p = Bridge.data.progress || 0, cx = r.w / 2, cy = r.h * 0.52, rad = Math.min(r.w, r.h) * 0.24;
      x.lineWidth = 7; x.lineCap = 'round'; x.strokeStyle = th.track;
      x.beginPath(); x.arc(cx, cy, rad, 0, Math.PI * 2); x.stroke();
      x.strokeStyle = th.accent;
      x.beginPath(); x.arc(cx, cy, rad, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * p / 100); x.stroke();
      r.text(p + '%', cx, cy + 8, 26, '700');
      var title = Bridge.data.title || '';
      if (title) r.text(title, cx, r.h - 16, 13, '400', th.muted);
    },
    inbox: function (t) {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('inbox_clean.webp', 0.38); r.mist(t, 2);
      r.text(Bridge.data.count != null ? Bridge.data.count + ' ورودی' : '', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    daily: function (t) {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('daily_timeline.webp', 0.40);
      var d = Bridge.data, blocks = d.blocks || [];
      for (var i = 0; i < blocks.length; i++) {
        var px = r.w * (i + 1) / (blocks.length + 1);
        x.fillStyle = blocks[i].done ? th.good : th.accent;
        x.beginPath(); x.arc(px, r.h * 0.55, 7, 0, Math.PI * 2); x.fill();
      }
      r.text((d.total || 0) + ' دقیقه برنامه', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    habits: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('habit_garden.webp', 0.42);
      var items = Bridge.data.items || [];
      for (var i = 0; i < items.length; i++) {
        var px = r.w * (i + 1) / (items.length + 1), grow = Math.min(1, (items[i].streak || 0) / 14);
        x.strokeStyle = th.good; x.lineWidth = 3;
        x.beginPath(); x.moveTo(px, r.h); x.lineTo(px, r.h - 30 - grow * 46); x.stroke();
        x.fillStyle = items[i].doneToday ? th.good : th.track;
        if (x.ellipse) { x.beginPath(); x.ellipse(px + 10, r.h - 34 - grow * 30, 11, 6, 0.5, 0, Math.PI * 2); x.fill(); }
      }
    },
    goals: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('goal_path.webp', 0.44);
      var items = Bridge.data.items || [];
      for (var i = 0; i < Math.min(4, items.length); i++) {
        var p = (items[i].progress || 0) / 100, px = r.w * (0.18 + i * 0.22), py = r.h * (0.78 - p * 0.36);
        x.fillStyle = th.accent; x.beginPath(); x.arc(px, py, 6, 0, Math.PI * 2); x.fill();
      }
    },
    focus: function (t) {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('focus_sea.webp', 0.46);
      x.strokeStyle = th.accent; x.lineWidth = 2;
      for (var k = 0; k < 2; k++) {
        x.beginPath();
        for (var px = 0; px <= r.w; px += 8) {
          var py = r.h * 0.58 + Math.sin(px / 42 + t * 0.35 + k) * (7 + k * 5);
          if (px === 0) x.moveTo(px, py); else x.lineTo(px, py);
        }
        x.stroke();
      }
      if (Bridge.data.remaining) r.text(Bridge.data.remaining, r.w / 2, r.h - 16, 14, '700');
    },
    energy: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('energy_calm.webp', 0.42);
      var items = Bridge.data.items || [];
      for (var i = 0; i < items.length; i++) {
        var bh = Math.max(3, (items[i].energy || 0) * r.h * 0.45 / 5);
        x.fillStyle = th.accent; x.fillRect(r.w * (i + 0.5) / (items.length || 1) - 8, r.h * 0.82 - bh, 16, bh);
      }
    },
    decisions: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('decisions_path.webp', 0.44);
      r.text((Bridge.data.count || 0) + ' تصمیم ثبتشده', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    finance: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('finance_chart.webp', 0.40);
      var inc = Bridge.data.income || 0, exp = Bridge.data.expense || 0, max = Math.max(inc, exp, 1);
      x.fillStyle = th.good; x.fillRect(r.w * 0.34, r.h * 0.8 - inc / max * r.h * 0.4, 28, inc / max * r.h * 0.4);
      x.fillStyle = th.danger; x.fillRect(r.w * 0.56, r.h * 0.8 - exp / max * r.h * 0.4, 28, exp / max * r.h * 0.4);
    },
    review: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('hero_dawn.webp', 0.34);
      var items = Bridge.data.items || [], n = items.length || 1;
      for (var i = 0; i < n; i++) {
        var bh = Math.max(2, (items[i].value || 0) * r.h * 0.45 / 10);
        x.fillStyle = th.accent; x.fillRect(r.w * (i + 0.5) / n - 6, r.h * 0.84 - bh, 12, bh);
      }
    },
    map: function () {
      var r = CanvasRenderer, x = r.ctx, th = ThemeController.get();
      r.base('goal_path.webp', 0.38);
      var items = Bridge.data.items || [], n = items.length || 1;
      for (var i = 0; i < n; i++) {
        var a = i / n * Math.PI * 2, px = r.w / 2 + Math.cos(a) * r.w * 0.25,
            py = r.h / 2 + Math.sin(a) * r.h * 0.24;
        x.fillStyle = th.accent; x.globalAlpha = 0.22;
        x.beginPath(); x.arc(px, py, 18, 0, Math.PI * 2); x.fill(); x.globalAlpha = 1;
        r.text(String(items[i].count || 0), px, py + 4, 12, '400');
      }
    },
    settings: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('settings_calm.webp', 0.36);
      r.text(Bridge.data.themeLabel || '', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    tasks: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('daily_timeline.webp', 0.34);
      r.text((Bridge.data.open || 0) + ' کار باز', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    notes: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('inbox_clean.webp', 0.32);
      r.text((Bridge.data.count || 0) + ' یادداشت', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    calendar: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('hero_dawn.webp', 0.32);
      r.text(Bridge.data.title || '', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    assistant: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('focus_sea.webp', 0.34);
      r.text(Bridge.data.status || '', r.w / 2, r.h - 16, 13, '400', th.muted);
    },
    search: function () {
      var r = CanvasRenderer, th = ThemeController.get();
      r.base('inbox_clean.webp', 0.30);
      r.text(Bridge.data.title || '', r.w / 2, r.h - 16, 13, '400', th.muted);
    }
  };

  var SceneManager = {
    current: 'dashboard',
    animatedScenes: ['calm', 'hero', 'dashboard', 'focus'],
    set: function (name) { if (Scenes[name]) this.current = name; },
    isAnimated: function () { return this.animatedScenes.indexOf(this.current) >= 0; },
    imageNames: function () {
      var map = {
        calm: [], hero: ['hero_dawn.webp'], dashboard: ['hero_dawn.webp'],
        inbox: ['inbox_clean.webp'], daily: ['daily_timeline.webp'],
        habits: ['habit_garden.webp'], goals: ['goal_path.webp'],
        focus: ['focus_sea.webp'], energy: ['energy_calm.webp'],
        decisions: ['decisions_path.webp'], finance: ['finance_chart.webp'],
        review: ['hero_dawn.webp'], map: ['goal_path.webp'],
        settings: ['settings_calm.webp'], tasks: ['daily_timeline.webp'],
        notes: ['inbox_clean.webp'], calendar: ['hero_dawn.webp'],
        assistant: ['focus_sea.webp'], search: ['inbox_clean.webp']
      };
      return map[this.current] || [];
    },
    render: function (t) {
      try { Scenes[this.current](t || 0); }
      catch (e) { ErrorHandler.capture(e); Fallback.show(e); }
    },
    list: function () { return Object.keys(Scenes); }
  };

  var Fallback = {
    shown: false,
    show: function () {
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
      MotionController.stop();
      AssetManager.ensure(SceneManager.imageNames(), function () {
        MotionController.refresh();
        MotionController.start(function (t) { SceneManager.render(t); }, SceneManager.isAnimated());
      });
    }
  };

  function boot() {
    try {
      var canvas = document.getElementById('scene');
      if (!canvas || !canvas.getContext) { Fallback.show('no canvas'); return; }
      CanvasRenderer.init(canvas);
      Bridge.read(); SceneManager.set(Bridge.scene);
      PerformanceController.refresh(Bridge.scene);
      if (typeof window !== 'undefined') {
        window.HamrahRefresh = function (scene) { PerformanceController.refresh(scene); };
        window.HamrahPause = function () { MotionController.stop(); };
        window.HamrahResume = function () { PerformanceController.refresh(SceneManager.current); };
        window.addEventListener('resize', function () { CanvasRenderer.resize(); SceneManager.render(0); });
        document.addEventListener('visibilitychange', function () {
          if (document.hidden) MotionController.stop(); else PerformanceController.refresh(SceneManager.current);
        });
      }
    } catch (e) { ErrorHandler.capture(e); Fallback.show(e); }
  }

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = {Bridge:Bridge, SceneManager:SceneManager, Scenes:Scenes,
      MotionController:MotionController, AssetManager:AssetManager,
      ThemeController:ThemeController, CanvasRenderer:CanvasRenderer,
      ImageRenderer:ImageRenderer, ErrorHandler:ErrorHandler, Fallback:Fallback,
      PerformanceController:PerformanceController, boot:boot};
  }
  boot();
})();
