package com.hamrahman.mylife.core;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

/** وضعیت واقعی دسترسی‌ها — بدون فرضگرفتن اینکه مجوز همیشه باقی میماند. */
public final class Permissions {
    private Permissions() {}

    public static final int REQ_NOTIFICATIONS = 771;
    public static final int REQ_AUDIO = 772;

    public static boolean audio(Context c) {
        return c.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void requestAudio(Activity a) {
        if (audio(a)) return;
        if (!SettingsGuard.shouldRequestPermission(
                Prefs.getBool(a, "perm_audio_requested", false), audio(a))) return;
        Prefs.putBool(a, "perm_audio_requested", true);
        a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
    }

    public static boolean notifications(Context c) {
        if (Build.VERSION.SDK_INT < 33) return true;
        return c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean exactAlarms(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    /** 0=present, 1=no hardware, 2=not enrolled, 3=secure lock required, 4=unsupported, 5=temporarily unavailable
     * framework-only: AndroidX در خط ساخت موجود نیست؛ از PackageManager و KeyguardManager استفاده میشود. */
    public static int biometric(Context c) {
        if (Build.VERSION.SDK_INT < 28) return 4;
        try {
            PackageManager pm = c.getPackageManager();
            boolean hardware = pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
                    || pm.hasSystemFeature(PackageManager.FEATURE_FACE)
                    || pm.hasSystemFeature(PackageManager.FEATURE_IRIS);
            if (!hardware) return 1;
            android.app.KeyguardManager km =
                    (android.app.KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
            if (km == null || !km.isKeyguardSecure()) return 3;
            return 0;
        } catch (Throwable t) {
            return 5;
        }
    }

    public static String biometricMessage(int status) {
        switch (status) {
            case 0: return "اثر انگشت / چهره در دسترس است";
            case 1: return "سختافزار بیومتریک در این دستگاه وجود ندارد";
            case 2: return "اثر انگشتی ثبت نشده است — از PIN استفاده کنید";
            case 3: return "نیاز به به‌روزرسانی امنیتی دستگاه است — از PIN استفاده کنید";
            case 5: return "حسگر موقتاً در دسترس نیست — از PIN استفاده کنید";
            default: return "این نسخه از بیومتریک پشتیبانی نمیکند — از PIN استفاده کنید";
        }
    }

    public static void requestNotifications(Activity a) {
        if (Build.VERSION.SDK_INT < 33 || notifications(a)) return;
        if (!SettingsGuard.shouldRequestPermission(
                Prefs.getBool(a, "perm_notif_requested", false), notifications(a))) return;
        Prefs.putBool(a, "perm_notif_requested", true);
        a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
    }

    public static void openNotificationSettings(Context c) {
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, c.getPackageName());
            c.startActivity(i);
        } catch (Exception e) {
            openAppSettings(c);
        }
    }

    public static void openExactAlarmSettings(Context c) {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            c.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + c.getPackageName())));
        } catch (Exception e) {
            openAppSettings(c);
        }
    }

    public static void openBiometricEnroll(Context c) {
        try {
            c.startActivity(new Intent(Settings.ACTION_BIOMETRIC_ENROLL));
        } catch (Exception e) {
            openAppSettings(c);
        }
    }

    public static void openAppSettings(Context c) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + c.getPackageName()));
            c.startActivity(i);
        } catch (Exception ignored) {}
    }

    public static String statusLine(Context c) {
        return "اعلان‌ها: " + (notifications(c) ? "فعال" : "غیر‌فعال")
                + "  ·  زمان بندی دقیق: " + (exactAlarms(c) ? "فعال" : "غیر‌فعال")
                + "  ·  بیومتریک: " + biometricMessage(biometric(c));
    }
}
