package com.hamrahman.mylife.core;

import android.content.Context;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/** رابط کنترلشدهٔ Java ↔ JavaScript — فقط داده‌های لازم برای نمایش، بدون دسترسی به SQLite/PIN/Keystore. */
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
        return !"dark".equals(Prefs.get(c, Prefs.KEY_THEME, "system"));
    }

    /** خطای JavaScript بدون افشای اطلاعات حساس به لایهٔ بومیreport میشود. */
    @JavascriptInterface public void reportError(String message) {
        Prefs.put(c, "visual_last_error", message == null ? "" : message.substring(0, Math.min(120, message.length())));
    }

    @JavascriptInterface public String getData() {
        Db db = Db.get(c);
        JSONObject root = new JSONObject();
        try {
            root.put("scene", scene);
            if ("dashboard".equals(scene)) {
                root.put("progress", Stats.dailyProgress(c));
                root.put("title", PersianDate.weekday(System.currentTimeMillis())
                        + " " + PersianDate.format(System.currentTimeMillis()));
                List<Models.Task> t = db.overdueTasks();
                JSONArray a = new JSONArray();
                for (int i = 0; i < Math.min(3, t.size()); i++) a.put(t.get(i).title);
                root.put("items", a);
            } else if ("habits".equals(scene)) {
                String key = PersianDate.dateKey(System.currentTimeMillis());
                JSONArray a = new JSONArray();
                for (Models.Habit h : db.habits(false)) {
                    JSONObject o = new JSONObject();
                    o.put("name", h.name); o.put("streak", db.streak(h.id));
                    o.put("doneToday", db.habitStatus(h.id, key) == 1);
                    a.put(o);
                }
                root.put("items", a);
            } else if ("goals".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Models.Goal g : db.goals(false)) {
                    JSONObject o = new JSONObject();
                    o.put("title", g.title);
                    o.put("progress", g.target <= 0 ? 0 : (int) (100 * g.current / g.target));
                    a.put(o);
                }
                root.put("items", a);
            } else if ("focus".equals(scene)) {
                root.put("title", "جلسهٔ تمرکز");
            } else if ("review".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Stats.Bucket b : Stats.tasksPerDay(c, 7)) {
                    JSONObject o = new JSONObject(); o.put("value", b.value); a.put(o);
                }
                root.put("items", a);
            } else if ("map".equals(scene)) {
                JSONArray a = new JSONArray();
                for (Models.LifeDomain d : db.domains()) {
                    JSONObject o = new JSONObject(); o.put("name", d.name); o.put("count", 0); a.put(o);
                }
                root.put("items", a);
            }
        } catch (Exception ignored) {}
        return root.toString();
    }
}
