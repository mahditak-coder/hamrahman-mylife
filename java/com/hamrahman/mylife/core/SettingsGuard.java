package com.hamrahman.mylife.core;

/** منطق خالص جلوگیری از حلقهٔ recreate و درخواست تکراری مجوز — قابل تست روی JVM. */
public final class SettingsGuard {
    private SettingsGuard() {}

    /** تن‌ها زمانی تم تغییر کرده که با مقدار ذخیره‌شده متفاوت باشد.
     *  فراخوانی post-Selection اسپینر با مقدار فعلی نباید recreate ایجاد کند. */
    public static boolean shouldApplyTheme(String stored, String selected) {
        if (stored == null || selected == null) return false;
        return !stored.equals(selected);
    }

    /** مجوز فقط زمانی دوباره درخواست میشود که قبلاً درخواست نشده و هنوز اعطا نشده باشد. */
    public static boolean shouldRequestPermission(boolean alreadyRequested, boolean granted) {
        return !alreadyRequested && !granted;
    }

    /** پذیرش یادآور تن‌ها در صورتی که آینده باشد. */
    public static boolean isFutureAlarm(long alarmAt, long now) {
        return alarmAt > now;
    }
}
