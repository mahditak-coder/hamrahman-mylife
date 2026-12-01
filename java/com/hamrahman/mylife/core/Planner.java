package com.hamrahman.mylife.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** منطق خالص ساخت برنامهٔ روز — بدون تغییرselfکار، فقط پیشنهاد قابل تأیید. */
public final class Planner {
    private Planner() {}

    public static class Slot {
        public long taskId;
        public String title = "";
        public int priority;
        public int startMin;
        public int durationMin;
        public boolean overdue;
    }

    public static class Result {
        public List<Slot> slots = new ArrayList<Slot>();
        public int totalMinutes;
        public int freeMinutes;
        public boolean overloaded;
    }

    /** اولویت ← فوریت ← موعد. مدت پیش‌فرض ۳۰ دقیقه، حداکثر ۴ اسلات. */
    public static Result build(List<Models.Task> tasks, int availableMinutes, long now) {
        Result r = new Result();
        List<Models.Task> candidates = new ArrayList<Models.Task>();
        for (Models.Task t : tasks) if (!t.done && !t.archived) candidates.add(t);
        candidates.sort(new Comparator<Models.Task>() {
            public int compare(Models.Task a, Models.Task b) {
                if (a.priority != b.priority) return b.priority - a.priority;
                long da = a.dueAt == 0 ? Long.MAX_VALUE : a.dueAt;
                long db2 = b.dueAt == 0 ? Long.MAX_VALUE : b.dueAt;
                return Long.compare(da, db2);
            }
        });
        int cursor = 9 * 60;
        for (int i = 0; i < Math.min(candidates.size(), 4); i++) {
            Models.Task t = candidates.get(i);
            int dur = t.estimatedMin > 0 ? Math.max(10, Math.min(180, t.estimatedMin)) : 30;
            if (cursor + dur > 22 * 60) break;
            Slot s = new Slot();
            s.taskId = t.id; s.title = t.title; s.priority = t.priority;
            s.startMin = cursor; s.durationMin = dur;
            s.overdue = t.dueAt > 0 && t.dueAt < now;
            r.slots.add(s);
            cursor += dur + 10;
        }
        for (Slot s : r.slots) r.totalMinutes += s.durationMin;
        r.freeMinutes = Math.max(0, availableMinutes - r.totalMinutes);
        r.overloaded = r.totalMinutes > availableMinutes;
        return r;
    }

    public static String clock(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        return String.format("%02d:%02d", h, m);
    }
}
