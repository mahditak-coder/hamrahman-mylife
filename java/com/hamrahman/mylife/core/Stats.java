package com.hamrahman.mylife.core;

import android.content.Context;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** محاسبهٔ آمار فقط از داده‌های واقعی ذخیره‌شده روی دستگاه. */
public final class Stats {
    private Stats() {}

    public static class Bucket { public String label; public int value; public String dateKey; }

    public static List<Bucket> tasksPerDay(Context c, int days) {
        Db db = Db.get(c);
        List<Bucket> out = new ArrayList<Bucket>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -(days - 1));
        for (int i = 0; i < days; i++) {
            long s = startOf(cal);
            Bucket b = new Bucket();
            b.dateKey = PersianDate.dateKey(s);
            int[] g = PersianDate.jdnToGregorian(PersianDate.gregorianToJdn(
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)));
            int[] p = PersianDate.fromGregorian(g[0], g[1], g[2]);
            b.label = PersianDate.digits(String.valueOf(p[2]));
            b.value = db.countCompletedBetween(s, s + 86400000L);
            out.add(b);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return out;
    }

    public static List<Bucket> habitsPerDay(Context c, int days) {
        Db db = Db.get(c);
        List<Bucket> out = new ArrayList<Bucket>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -(days - 1));
        for (int i = 0; i < days; i++) {
            String key = PersianDate.dateKey(cal.getTimeInMillis());
            Bucket b = new Bucket();
            b.dateKey = key;
            int[] g = PersianDate.jdnToGregorian(PersianDate.gregorianToJdn(
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)));
            int[] p = PersianDate.fromGregorian(g[0], g[1], g[2]);
            b.label = PersianDate.digits(String.valueOf(p[2]));
            b.value = countHabitDoneOn(db, key);
            out.add(b);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return out;
    }

    private static int countHabitDoneOn(Db db, String key) {
        int n = 0;
        for (Models.HabitLog l : db.logsBetween(key, key)) if (l.status == 1) n++;
        return n;
    }

    public static int dailyProgress(Context c) {
        Db db = Db.get(c);
        List<Models.Task> today = db.todayTasks();
        List<Models.Habit> habits = db.habits(true);
        int doneT = 0;
        for (Models.Task t : today) if (t.done) doneT++;
        int doneH = 0;
        String key = PersianDate.dateKey(System.currentTimeMillis());
        for (Models.Habit h : habits) if (db.habitStatus(h.id, key) == 1) doneH++;
        int total = today.size() + habits.size();
        if (total == 0) return 0;
        return (int) Math.round(100.0 * (doneT + doneH) / total);
    }

    public static long startOf(Calendar cal) {
        Calendar x = (Calendar) cal.clone();
        x.set(Calendar.HOUR_OF_DAY, 0); x.set(Calendar.MINUTE, 0);
        x.set(Calendar.SECOND, 0); x.set(Calendar.MILLISECOND, 0);
        return x.getTimeInMillis();
    }
}
