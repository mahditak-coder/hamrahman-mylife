package com.hamrahman.mylife.core;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.hamrahman.mylife.App;
import com.hamrahman.mylife.ui.MainActivity;

/** اعلان محلی — بدون افشای محتوا، بدون نیاز به اینترنت. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        Intent open = new Intent(c, MainActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent pi = PendingIntent.getActivity(c, 1, open, flags);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(c, App.CHANNEL_REMINDERS);
        else b = new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("یادآوری همراه من")
                .setContentText("یک کار یا عادت منتظر شماست")
                .setContentIntent(pi)
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT >= 21) b.setPriority(Notification.PRIORITY_HIGH);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        int nid = 100 + intent.getIntExtra("id", 0);
        // جلوگیری از اعلان تکراری هنگام راهاندازی مجدد یا دوباره زمان بندی
        nm.cancel(nid);
        nm.notify(nid, b.build());
    }
}
