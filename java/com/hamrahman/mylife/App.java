package com.hamrahman.mylife;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public class App extends Application {
    public static final String CHANNEL_REMINDERS = "reminders";
    /** زمان آخرین تعامل کاربر با برنامه (برای قفل خودکار). */
    public static long lastInteraction = 0;
    public static boolean locked = true;
    private static App instance;

    public static App get() { return instance; }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        createChannel();
        lastInteraction = System.currentTimeMillis();
        locked = true;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(CHANNEL_REMINDERS, "یادآوری‌ها",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("یادآوری کار‌ها و عادت‌ها");
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }
    }

    public static void touch() { lastInteraction = System.currentTimeMillis(); }

    /** آیا باید کاربر قفل شود؟ */
    public static boolean shouldLock(Context c) {
        boolean enabled = com.hamrahman.mylife.core.Prefs.getBool(c, "pin_lock_enabled", false);
        if (!enabled || !com.hamrahman.mylife.core.Crypto.hasPin(c)) return false;
        if (locked) return true;
        int minutes = com.hamrahman.mylife.core.Prefs.getInt(c, "auto_lock_minutes", 5);
        return minutes > 0 && System.currentTimeMillis() - lastInteraction > minutes * 60000L;
    }
}
