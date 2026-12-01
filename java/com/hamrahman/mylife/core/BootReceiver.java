package com.hamrahman.mylife.core;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** پس از روشن شدن گوشی یا نصب نسخهٔ جدید، یادآوری‌ها دوباره تنظیم میشوند. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        try { ReminderScheduler.reschedule(c); } catch (Exception ignored) {}
    }
}
