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

/** یادآوریهای محلی — کاملاً آفلاین، بدون هیچ سرویس خارجی.
 *  محتوای اعلانها حساس نیست و عنوان کارها در آنها افشا نمیشود. */
public final class ReminderScheduler {
    private ReminderScheduler() {}
    private static final String IDS = "alarm_ids";

    public static void reschedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        cancelAll(c, am);
        Db db = Db.get(c);
        List<Models.Task> tasks = db.tasks("archived=0 AND done=0 AND due_at>0 AND reminder_minutes>0", null, "due_at ASC");
        long now = System.currentTimeMillis();
        for (Models.Task t : tasks) {
            long at = t.dueAt - t.reminderMinutes * 60000L;
            if (at < now) continue;
            set(c, am, (int) (t.id % 100000), at);
        }
        for (Models.Habit h : db.habits(true)) {
            if (h.timeMinutes < 0) continue;
            for (int day = 0; day < 2; day++) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, day);
                cal.set(Calendar.HOUR_OF_DAY, h.timeMinutes / 60);
                cal.set(Calendar.MINUTE, h.timeMinutes % 60);
                cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
                long at = cal.getTimeInMillis();
                if (at > now) set(c, am, 200000 + (int) h.id * 2 + day, at);
            }
        }
    }

    private static void set(Context c, AlarmManager am, int id, long at) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra("id", id);
        PendingIntent pi = PendingIntent.getBroadcast(c, id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_IMMUTABLE : 0));
        if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        else am.setExact(AlarmManager.RTC_WAKEUP, at, pi);
        Set<String> ids = load(c);
        ids.add(String.valueOf(id));
        c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).edit()
                .putStringSet(IDS, ids).apply();
    }

    private static void cancelAll(Context c, AlarmManager am) {
        Set<String> ids = load(c);
        for (String s : ids) {
            try {
                int id = Integer.parseInt(s);
                Intent i = new Intent(c, ReminderReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(c, id, i,
                        PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_IMMUTABLE : 0));
                am.cancel(pi);
            } catch (Exception ignored) {}
        }
        c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).edit().putStringSet(IDS, new HashSet<String>()).apply();
    }

    private static Set<String> load(Context c) {
        Set<String> s = c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE).getStringSet(IDS, new HashSet<String>());
        return s == null ? new HashSet<String>() : new HashSet<String>(s);
    }
}
