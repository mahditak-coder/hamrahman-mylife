#!/usr/bin/env python3
"""تست مرورگر واقعی Chromium: اجرای JS، بارگذاری تصاویر و اسکرینشات قبل/بعد."""
import json, os, subprocess, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
B = os.path.join(ROOT, "tests", "browser")
OUT = os.path.join(B, "screenshots")
os.makedirs(OUT, exist_ok=True)
SCENES = ["dashboard", "inbox", "daily", "habits", "goals", "map",
          "focus", "review", "finance", "settings"]

def url(harness, scene, extra=""):
    return "file://" + os.path.join(B, harness).replace(" ", "%20") + "?scene=" + scene + extra

def chromium(args):
    cmd = ["chromium-browser", "--headless", "--no-sandbox", "--disable-gpu",
           "--disable-dev-shm-usage", "--allow-file-access-from-files",
           "--virtual-time-budget=2500"] + args
    return subprocess.run(cmd, capture_output=True, text=True, timeout=60)

def shot(harness, scene, width, name, extra=""):
    p = os.path.join(OUT, name)
    r = chromium(["--window-size=%d,300" % width, "--screenshot=" + p,
                  url(harness, scene, extra)])
    return os.path.exists(p) and os.path.getsize(p) > 2000

results = {"browser": "chromium-browser", "scenes": {}, "sizes": {}, "js_errors": []}
for s in SCENES:
    before = shot("before.html", s, 393, "before_%s_393.png" % s)
    after = shot("after.html", s, 393, "after_%s_393.png" % s, "&theme=dark")
    d = chromium(["--dump-dom", url("after.html", s, "&theme=dark")])
    js_ok = 'id="scene" width="' in d.stdout and "<title>JS_ERROR" not in d.stdout
    if not js_ok:
        results["js_errors"].append(s)
    results["scenes"][s] = {"before": before, "after": after, "js": js_ok}

for w in (360, 393, 500):
    results["sizes"][str(w)] = shot("after.html", "dashboard", w,
                                    "after_dashboard_%d.png" % w, "&theme=dark")
results["light_theme"] = shot("after.html", "dashboard", 393,
                              "after_dashboard_light_393.png", "&theme=light")
results["reduced_motion"] = shot("after.html", "dashboard", 393,
                                 "after_dashboard_reduced.png", "&motion=reduced&theme=dark")
results["power_save"] = shot("after.html", "dashboard", 393,
                             "after_dashboard_power.png", "&power=1&theme=dark")

with open(os.path.join(B, "browser_report.json"), "w") as f:
    json.dump(results, f, ensure_ascii=False, indent=2)

ok = all(v["before"] and v["after"] and v["js"] for v in results["scenes"].values())
ok = ok and all(results["sizes"].values()) and results["light_theme"] and not results["js_errors"]
print("BROWSER TESTS:", "PASS" if ok else "FAIL",
      "scenes", len(results["scenes"]), "sizes", len(results["sizes"]),
      "js_errors", results["js_errors"])
sys.exit(0 if ok else 1)
