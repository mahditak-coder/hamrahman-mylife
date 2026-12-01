package com.hamrahman.mylife.core;

import android.content.Context;
import android.content.SharedPreferences;

/** تنظیمات غیرمحرمانه — هیچ کلید یا رمزی اینجا ذخیره نمیشود. */
public final class Prefs {
    public static final String NAME = "app_prefs";
    private Prefs() {}
    private static SharedPreferences sp(Context c) { return c.getSharedPreferences(NAME, Context.MODE_PRIVATE); }

    public static String get(Context c, String key, String def) { return sp(c).getString(key, def); }
    public static void put(Context c, String key, String value) { sp(c).edit().putString(key, value).apply(); }
    public static int getInt(Context c, String key, int def) { return sp(c).getInt(key, def); }
    public static void putInt(Context c, String key, int value) { sp(c).edit().putInt(key, value).apply(); }
    public static boolean getBool(Context c, String key, boolean def) { return sp(c).getBoolean(key, def); }
    public static void putBool(Context c, String key, boolean value) { sp(c).edit().putBoolean(key, value).apply(); }

    public static final String KEY_THEME = "theme";           // light|dark|system
    public static final String KEY_PIN_LOCK = "pin_lock_enabled";
    public static final String KEY_AUTO_LOCK = "auto_lock_minutes";
    public static final String KEY_AI_ENABLED = "ai_enabled";
    public static final String KEY_AI_BASE = "ai_base_url";
    public static final String KEY_AI_MODEL = "ai_model";
    public static final String KEY_LAST_UNLOCK = "last_unlock";
    public static final String KEY_SETUP_DONE = "setup_done";
    public static final String KEY_HARD_DAY = "hard_day_enabled";
    public static final String KEY_REDUCE_MOTION = "reduce_motion";
    public static final String KEY_POWER_SAVE = "power_save";
}
