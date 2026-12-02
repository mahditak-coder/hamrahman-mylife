package com.hamrahman.mylife.core;

import android.content.Context;
import android.content.res.Configuration;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/** رابط کنترلشدهٔ Java ↔ JavaScript — فقط اطلاعات نمایشی، بدون دسترسی به SQLite/PIN/Keystore. */
public final class VisualBridge {
    private final Context c;
    private final String scene;

    public VisualBridge(Context c, String scene) { this.c = c; this.scene = scene; }

    @JavascriptInterface public boolean reducedMotion() {
        return Prefs.getBool(c, "reduce_motion", false);
    }
    @JavascriptInterface public boolean powerSave() {
        return Prefs.getBool(c, "power_save", false);
    }
    @JavascriptInterface public boolean lightTheme() {
        String t = Prefs.get(c, Prefs.KEY_THEME, "system");
        if ("light".equals(t)) return true;
        if ("dark".equals(t)) return false;
        int mask = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask != Configuration.UI_MODE_NIGHT_YES;
    }
    @JavascriptInterface public void reportError(String message) {
        Prefs.put(c, "visual_last_error", message == null ? "" : message.substring(0, Math.min(120, message.length())));
    }

    @JavascriptInterface public String getData() {
        Db db = Db.get(c);
        JSONObject root = new JSONObject();
        try {
            long now = System.currentTimeMillis();
            root.put("scene", scene);
            if ("calm".equals(scene)) {
                root.put("title", "فضای آرام همراه من");
            } else if ("dashboard".equals(scene)) {
                root.put("progress", Stats.dailyProgress(c));
                root.put("title", PersianDate.weekday(now) + " " + PersianDate.format(now));
                JSONArray a = new JSONArray();
                for (Models.Task t : db.overdueTasks().subList(0, Math.min(3, db.overdueTasks().size())))
                    a.put(t.title);
                root.put("items", a);
            } else if ("inbox".equals(scene)) {
                root.put("count", db.inboxNewCount());
            } else if ("daily".equals(scene)) {
                List<Models.PlanBlock> blocks = db.plan(PersianDate.dateKey(now));
                int total = 0; JSONArray a = new JSONArray();
                for (Models.PlanBlock b : blocks) {
                    total += b.durationMin; JSONObject o = new JSONObject();
                    o.put("done", b.done); a.put(o);
                }
                root.put("blocks", a); root.put("total", total);
            } else if ("habits".equals(scene)) {
                String key = PersianDate.dateKey(now); JSONArray a = new JSONArray();
                for (Models.Habit h : db.habits(false)) {
                    JSONObject o = new JSONObject();
                    o.put("name", h.name); o.put("streak", db.streak(h.id));
                    o.put("doneToday", db.habitStatus(h.id, key) == 1); a.put(o);
                }
                root.put("items", a);
            } else if ("goals".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Models.Goal g : db.goals(false)) {
                    JSONObject o = new JSONObject(); o.put("title", g.title);
                    o.put("progress", g.target <= 0 ? 0 : (int) (100 * g.current / g.target)); a.put(o);
                }
                root.put("items", a);
            } else if ("focus".equals(scene)) {
                boolean running = Prefs.getBool(c, "focus_running", false);
                long end = Long.parseLong(Prefs.get(c, "focus_end", "0"));
                if (running && end > now) {
                    long sec = (end - now) / 1000;
                    root.put("remaining", String.format("%02d:%02d", sec / 60, sec % 60));
                }
            } else if ("energy".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Models.EnergyLog e : db.energyBetween(
                        PersianDate.dateKey(now - 7L * 86400000L), PersianDate.dateKey(now))) {
                    JSONObject o = new JSONObject(); o.put("energy", e.energy); a.put(o);
                }
                root.put("items", a);
            } else if ("decisions".equals(scene)) {
                root.put("count", db.decisions(null).size());
            } else if ("finance".equals(scene)) {
                long from = now - 30L * 86400000L, to = now + 86400000L;
                root.put("income", db.financeTotal("income", from, to) / 100);
                root.put("expense", db.financeTotal("expense", from, to) / 100);
            } else if ("review".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Stats.Bucket b : Stats.tasksPerDay(c, 7)) {
                    JSONObject o = new JSONObject(); o.put("value", b.value); a.put(o);
                }
                root.put("items", a);
            } else if ("map".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Models.LifeDomain d : db.domains()) {
                    JSONObject o = new JSONObject(); o.put("name", d.name);
                    int count = domainCount(db, d.name, now);
                    o.put("count", count); o.put("hasData", count > 0); a.put(o);
                }
                root.put("items", a);
            } else if ("settings".equals(scene)) {
                root.put("themeLabel", lightTheme() ? "تم روشن" : "تم تاریک");
            } else if ("tasks".equals(scene)) {
                root.put("open", db.tasks("archived=0 AND done=0", null, "id").size());
            } else if ("notes".equals(scene)) {
                root.put("count", db.notes(false, null).size());
            } else if ("calendar".equals(scene)) {
                root.put("title", PersianDate.format(now));
            } else if ("assistant".equals(scene)) {
                root.put("status", Prefs.getBool(c, Prefs.KEY_AI_ENABLED, false)
                        ? "دستیار فعال" : "دستیار اختیاری");
            } else if ("search".equals(scene)) {
                root.put("title", "جستجوی سراسری");
            }
        } catch (Exception ignored) {}
        return root.toString();
    }

    /** شمارش واقعی — نه امتیاز و مقدار ساختگی. */
    private static int domainCount(Db db, String name, long now) {
        if (name.contains("مالی")) return db.transactions(null, 0, 0).size();
        if (name.contains("سلامت")) return db.habits(false).size();
        if (name.contains("یادگیری")) return db.goals(false).size();
        if (name.contains("پروژه")) return db.projects().size();
        if (name.contains("آرامش")) return db.focusSessions(now - 30L * 86400000L, now).size();
        if (name.contains("روابط")) return db.notes(false, null).size();
        return db.tasks(null, null, "id").size();
    }
}
