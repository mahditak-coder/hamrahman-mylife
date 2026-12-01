package com.hamrahman.mylife.core;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** یادآوری‌های محلی واقعی: AlarmManager + BroadcastReceiver، بدون سرویس خارجی.
 *  محتوای اعلان‌ها حساس نیست و عنوان کار‌ها در آن‌ها افشا نمیشود. */
public final class ReminderScheduler {
    private ReminderScheduler() {}
    private static final String IDS = "alarm_ids";

    public static void reschedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        cancelAll(c, am);
        Db db = Db.get(c);
        List<Models.Task> tasks = db.tasks("archived=0 AND done=0 AND due_at>0 AND reminder_minutes>0", null, "due_at ASC");
        long now = System.currentTimeMillis();
        for (Models.Task t : tasks) {
            long at = t.dueAt - t.reminderMinutes * 60000L;
            if (!SettingsGuard.isFutureAlarm(at, now)) continue;
            set(c, am, (int) (t.id % 100000), at);
        }
        for (Models.Habit h : db.habits(true)) {
            if (h.timeMinutes < 0) continue;
            for (int day = 0; day < 2; day++) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, day);
                cal.set(Calendar.HOUR_OF_DAY, h.timeMinutes / 60);
                cal.set(Calendar.MINUTE, h.timeMinutes % 60);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                long at = cal.getTimeInMillis();
                if (SettingsGuard.isFutureAlarm(at, now))
                    set(c, am, 200000 + (int) h.id * 2 + day, at);
            }
        }
        for (Models.Event e : db.events(now, now + 30L * 86400000L)) {
            if (e.reminderMinutes <= 0) continue;
            long at = e.startAt - e.reminderMinutes * 60000L;
            if (SettingsGuard.isFutureAlarm(at, now)) set(c, am, 300000 + (int) (e.id % 100000), at);
        }
        for (Models.FinanceTx t : db.transactions(null, 0, 0)) {
            if (t.paid || t.dueAt <= 0) continue;
            if (SettingsGuard.isFutureAlarm(t.dueAt, now))
                set(c, am, 500000 + (int) (t.id % 100000), t.dueAt);
        }
    }

    /** لغو یادآور یک کار هنگام تکمیل یا حذف. */
    public static void cancelTask(Context c, long taskId) {
        cancel(c, (int) (taskId % 100000));
    }

    public static void scheduleFocus(Context c, long at) {
        if (SettingsGuard.isFutureAlarm(at, System.currentTimeMillis())) set(c,
                (AlarmManager) c.getSystemService(Context.ALARM_SERVICE), 400001, at);
    }

    public static void cancelFocus(Context c) { cancel(c, 400001); }

    public static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            am.cancel(pi(c, id));
            Set<String> ids = load(c);
            ids.remove(String.valueOf(id));
            c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).edit()
                    .putStringSet(IDS, ids).apply();
        } catch (Exception ignored) {}
    }

    private static PendingIntent pi(Context c, int id) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra("id", id);
        return PendingIntent.getBroadcast(c, id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31
                        ? PendingIntent.FLAG_IMMUTABLE : 0));
    }

    private static void set(Context c, AlarmManager am, int id, long at) {
        PendingIntent pi = pi(c, id);
        boolean exact = Permissions.exactAlarms(c);
        if (exact) {
            if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setExact(AlarmManager.RTC_WAKEUP, at, pi);
        } else {
            // بدون مجوز زمان بندی دقیق، یادآور هنوز کار میکند (کمترین تأخیر مجاز سیستم).
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
        Set<String> ids = load(c);
        ids.add(String.valueOf(id));
        c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).edit()
                .putStringSet(IDS, ids).apply();
    }

    private static void cancelAll(Context c, AlarmManager am) {
        for (String s : load(c)) {
            try { am.cancel(pi(c, Integer.parseInt(s))); } catch (Exception ignored) {}
        }
        c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).edit()
                .putStringSet(IDS, new HashSet<String>()).apply();
    }

    private static Set<String> load(Context c) {
        Set<String> s = c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE)
                .getStringSet(IDS, new HashSet<String>());
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }
}
