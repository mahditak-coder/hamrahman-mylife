package com.hamrahman.mylife.core;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** تجزیهٔ خروجی مدل به فهرست عمل — بدون وابستگی به اندروید (قابل تست روی JVM). */
public final class ActionParser {
    private ActionParser() {}

    public static class Action {
        public String type = "task";
        public String title = "";
        public String detail = "";
        public int priority = 1;
        public int dueOffsetDays = 0;
        public int reminderMinutes = 0;
        public double target = 1;
        public String basis = "";
        public String display() {
            String d = "task".equals(type) ? "کار" : "habit".equals(type) ? "عادت"
                    : "goal".equals(type) ? "هدف" : "یادداشت";
            return d + ": " + title + (detail.length() > 0 ? " — " + detail : "")
                    + (basis.length() > 0 ? "\n    مبنا: " + basis : "");
        }
    }

    public static List<Action> parse(String response) throws Exception {
        List<Action> out = new ArrayList<Action>();
        String s = response == null ? "" : response.trim();
        if (s.startsWith("```")) {
            int a = s.indexOf('\n'), z = s.lastIndexOf("```");
            if (a >= 0 && z > a) s = s.substring(a + 1, z).trim();
        }
        int b = s.indexOf('['), e = s.lastIndexOf(']');
        if (b < 0 || e < b) throw new IllegalStateException("پاسخ مدل قابل تجزیه نیست");
        JSONArray arr = new JSONArray(s.substring(b, e + 1));
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Action a2 = new Action();
            a2.type = o.optString("type", "task");
            if (!"task".equals(a2.type) && !"habit".equals(a2.type)
                    && !"goal".equals(a2.type) && !"note".equals(a2.type)) a2.type = "task";
            a2.title = o.optString("title", "").trim();
            a2.detail = o.optString("detail", "").trim();
            a2.priority = Math.max(0, Math.min(3, o.optInt("priority", 1)));
            a2.dueOffsetDays = Math.max(0, Math.min(365, o.optInt("due_offset_days", 0)));
            a2.reminderMinutes = Math.max(0, Math.min(10080, o.optInt("reminder_minutes", 0)));
            a2.target = o.optDouble("target", 1);
            a2.basis = o.optString("basis", "").trim();
            if (a2.title.length() > 0) out.add(a2);
        }
        return out;
    }
}
