/* تست واقعی اجرای JavaScript موتور بصری با DOM/Canvas شبیهسازی شده در Node.
   این جایگزین تست گوشی نیست؛ فقط اجرای کد و اتصال Bridge را اثبات میکند. */
const assert = require('assert');

const calls = {fillRect: 0, arc: 0, fillText: 0, drawImage: 0, stroke: 0, fill: 0};
const gradient = {addColorStop() {}};
const ctx = new Proxy({}, {
  get(t, p) {
    if (p === 'createLinearGradient') return () => gradient;
    if (p === 'canvas') return {width: 360, height: 160};
    if (typeof p === 'string' && p in calls) return () => { calls[p]++; };
    if (p === 'setTransform' || p === 'beginPath' || p === 'moveTo' || p === 'lineTo' ||
        p === 'closePath' || p === 'quadraticCurveTo' || p === 'save' || p === 'restore' ||
        p === 'ellipse' || p === 'clearRect') return () => {};
    return undefined;
  },
  set() { return true; }
});
const canvas = {clientWidth: 360, clientHeight: 160, width: 0, height: 0, getContext: () => ctx};
const label = {textContent: ''};
global.document = {
  hidden: false,
  getElementById: id => id === 'scene' ? canvas : label,
  addEventListener() {}
};
global.location = {search: '?scene=dashboard'};
global.devicePixelRatio = 1;
global.rafCalls = 0;
global.requestAnimationFrame = () => { global.rafCalls++; return 1; };
global.cancelAnimationFrame = () => {};
global.Image = class {
  set src(v) { this._src = v; if (this.onload) this.onload(); }
};
const bridgeData = {
  title: 'شنبه ۱ آذر', progress: 42,
  items: [{title: 'کار', streak: 6, doneToday: true, progress: 60, value: 3, count: 2}]
};
let reported = null;
global.window = {
  HamrahBridge: {
    getData: () => JSON.stringify(bridgeData),
    reducedMotion: () => false,
    powerSave: () => false,
    lightTheme: () => false,
    reportError: m => { reported = m; }
  },
  addEventListener() {}
};

const V = require('../assets/visual/app.js');
let pass = 0, fail = 0;
function ok(name, cond) {
  if (cond) { pass++; console.log('PASS  ' + name); }
  else { fail++; console.log('FAIL  ' + name); }
}

ok('bridge data reaches scene', V.Bridge.data.progress === 42);
ok('scene manager selected dashboard', V.SceneManager.current === 'dashboard');
const requiredScenes = ['calm', 'hero', 'dashboard', 'inbox', 'daily', 'habits', 'goals', 'focus',
  'energy', 'decisions', 'finance', 'review', 'map', 'settings', 'tasks', 'notes',
  'calendar', 'assistant', 'search'];
ok('all required scenes registered', requiredScenes.every(s => !!V.Scenes[s]));
ok('scene manager lists every scene', V.SceneManager.list().length === requiredScenes.length);
ok('canvas rendered', calls.fillRect > 0 || calls.arc > 0);
ok('text uses local Persian font stack',
  require('fs').readFileSync('assets/visual/style.css', 'utf8').includes("font-family: 'HamrahUI'"));
ok('all art assets declared', V.AssetManager.names.length >= 10,
  V.AssetManager.names.join(','));
ok('scene loads only its own image', V.SceneManager.imageNames().length <= 2,
  V.SceneManager.imageNames().join(','));
ok('text drawn', calls.fillText > 0);
ok('no JavaScript errors', V.ErrorHandler.errors.length === 0, V.ErrorHandler.errors.join(','));

for (const s of requiredScenes) {
  V.SceneManager.set(s);
  calls.arc = 0; calls.fillRect = 0;
  V.SceneManager.render(12);
  ok('scene renders: ' + s, calls.arc + calls.fillRect > 0);
}

V.window = global.window;
global.window.HamrahBridge.reducedMotion = () => true;
V.MotionController.refresh();
ok('reduced motion stops animation loop', V.MotionController.enabled === false);
ok('only animated scenes enter RAF loop',
  V.SceneManager.animatedScenes.length === 4 &&
  V.SceneManager.animatedScenes.indexOf('habits') === -1);
const beforeStatic = global.rafCalls;
V.MotionController.start(function () {}, false);
ok('static scene does not request animation frames', global.rafCalls === beforeStatic);
global.window.HamrahBridge.powerSave = () => true;
V.MotionController.refresh();
ok('power save stops animation loop', V.MotionController.enabled === false);

const good = V.Scenes.dashboard;
V.Scenes.__broken = () => { throw new Error('test failure'); };
V.SceneManager.set('__broken');
V.SceneManager.render(0);
ok('fallback appears on render error', V.Fallback.shown === true && reported !== null);
V.Scenes.dashboard = good;

console.log('\nVISUAL ENGINE TESTS: PASS=' + pass + ' FAIL=' + fail);
process.exit(fail ? 1 : 0);
