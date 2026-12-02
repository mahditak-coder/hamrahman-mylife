package com.hamrahman.mylife.core;

import java.util.List;

/** پیشنهاد «الان چه کاری انجام بدهم؟» — کاملاً قاعدهمحور و آفلاین. */
public final class DailyAdvisor {
    private DailyAdvisor() {}

    public static class HabitState {
        public long id;
        public String name = "";
        public boolean doneToday;
        public int streak;
        public HabitState(long id, String name, boolean doneToday, int streak) {
            this.id = id; this.name = name; this.doneToday = doneToday; this.streak = streak;
        }
    }

    public static class Suggestion {
        public String kind = "task";       // task|habit|break
        public long refId;
        public String title = "";
        public String reason = "";
        public int minutes;
        public boolean shrink;
    }

    public static Suggestion suggest(int energy, int availableMinutes,
                                     List<Models.Task> tasks, List<HabitState> habits) {
        Suggestion s = new Suggestion();
        if (tasks == null) tasks = new java.util.ArrayList<Models.Task>();
        if (habits == null) habits = new java.util.ArrayList<HabitState>();

        if (energy <= 2) {
            for (Models.Task t : tasks) {
                if (t.done || t.archived) continue;
                int dur = t.estimatedMin > 0 ? t.estimatedMin : 30;
                if (dur <= 25 && dur <= availableMinutes) {
                    fill(s, "task", t.id, t.title, "انرژی پایین است؛ یک کار کوچک و مشخص تمام شود", dur);
                    return s;
                }
            }
            for (HabitState h : habits) {
                if (!h.doneToday) {
                    fill(s, "habit", h.id, h.name, "یک قدم کوچک برای حفظ استمرار", 10);
                    return s;
                }
            }
        }

        for (Models.Task t : tasks) {
            if (t.done || t.archived || t.priority < 3) continue;
            int dur = t.estimatedMin > 0 ? t.estimatedMin : 30;
            fill(s, "task", t.id, t.title, "کار فوری با بالاترین اولویت", Math.min(dur, availableMinutes));
            s.shrink = dur > availableMinutes;
            return s;
        }
        for (Models.Task t : tasks) {
            if (t.done || t.archived || t.dueAt <= 0 || t.dueAt > System.currentTimeMillis()) continue;
            fill(s, "task", t.id, t.title, "کار عقب‌افتاده را امروز جبران کنید", Math.min(30, availableMinutes));
            return s;
        }
        for (HabitState h : habits) {
            if (!h.doneToday && h.streak > 0) {
                fill(s, "habit", h.id, h.name, "استمرار " + h.streak + " روزه ارزشمند است", 10);
                return s;
            }
        }
        for (Models.Task t : tasks) {
            if (t.done || t.archived) continue;
            fill(s, "task", t.id, t.title, "نزدیکترین کار باقیمانده", Math.min(30, availableMinutes));
            return s;
        }
        fill(s, "break", 0, "استراحت کوتاه", "کاری باقی نمانده؛ یک استراحت آرام مفید است", 10);
        return s;
    }

    private static void fill(Suggestion s, String kind, long id, String title, String reason, int minutes) {
        s.kind = kind; s.refId = id; s.title = title; s.reason = reason;
        s.minutes = Math.max(5, minutes);
    }
}
