package com.hamrahman.mylife.core;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** پشتیبان گیری و بازیابی واقعی: رمزگذاری AES-GCM، نسخهبندی، اعتبارسنجی و بازیابی روی نصب تازه. */
public final class BackupManager {
    private BackupManager() {}
    public static final int VERSION = 1;
    public static final String[] TABLES = {"projects", "tasks", "habits", "habit_logs", "goals", "goal_steps",
            "notes", "settings", "inbox_items", "daily_plan", "events", "focus_sessions", "energy_logs",
            "decisions", "finance_tx", "life_domains", "assistant_messages"};
    private static final String[] SAFE_SETTINGS = {"theme", "auto_lock_minutes", "pin_lock_enabled",
            "ai_enabled", "ai_base_url", "ai_model", "ai_daily_limit"};

    public static final int REQ_EXPORT = 4311;
    public static final int REQ_IMPORT = 4312;
    public static final int REQ_EXPORT_JSON = 4313;
    public static final int REQ_IMPORT_JSON = 4314;

    public static void pickExport(Activity a) {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/octet-stream");
        i.putExtra(Intent.EXTRA_TITLE, "hamrahman-backup-" + PersianDate.dateKey(System.currentTimeMillis()) + ".hmb");
        a.startActivityForResult(i, REQ_EXPORT);
    }

    public static void pickImport(Activity a) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        a.startActivityForResult(i, REQ_IMPORT);
    }

    private static byte[] readAll(Context c, Uri uri) throws Exception {
        InputStream in = c.getContentResolver().openInputStream(uri);
        if (in == null) throw new Exception("فایل قابل خواندن نیست");
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally { in.close(); }
    }

    /** تمام جدول‌ها (سازگاری با نسخهٔ قبلی). */
    public static String exportTo(Context c, Uri uri, char[] password) throws Exception {
        return exportTo(c, uri, password, new boolean[]{true, true, true});
    }

    /** گروه‌ها: ۰ هسته، ۱ رشد، ۲ تکمیلی — کلید API هیچگاه شامل نمیشود. */
    public static String exportTo(Context c, Uri uri, char[] password, boolean[] groups) throws Exception {
        Db db = Db.get(c);
        JSONObject root = new JSONObject();
        root.put("app", "hamrahman");
        root.put("format", "hamrahman-backup-data");
        root.put("v", VERSION);
        root.put("created", System.currentTimeMillis());
        JSONObject tables = new JSONObject();
        int records = 0;
        for (String table : selectedTables(groups)) {
            JSONArray arr = new JSONArray();
            Cursor cur;
            if ("settings".equals(table)) {
                List<String> keys = new ArrayList<String>(Arrays.asList(SAFE_SETTINGS));
                StringBuilder ph = new StringBuilder();
                for (int i = 0; i < keys.size(); i++) ph.append(i == 0 ? "?" : ",?");
                cur = db.r().query("settings", new String[]{"key", "value"}, "key IN (" + ph + ")",
                        keys.toArray(new String[0]), null, null, null);
            } else {
                cur = db.r().query(table, null, null, null, null, null, null);
            }
            try {
                String[] cols = cur.getColumnNames();
                while (cur.moveToNext()) {
                    JSONObject row = new JSONObject();
                    for (String col : cols) {
                        int idx = cur.getColumnIndex(col);
                        switch (cur.getType(idx)) {
                            case 1: row.put(col, cur.getLong(idx)); break;
                            case 2: row.put(col, cur.getDouble(idx)); break;
                            case 0: row.put(col, JSONObject.NULL); break;
                            default: row.put(col, cur.getString(idx));
                        }
                    }
                    arr.put(row); records++;
                }
            } finally { cur.close(); }
            tables.put(table, arr);
        }
        root.put("tables", tables);
        root.put("records", records);
        root.put("checksum", Crypto.sha256(tables.toString().getBytes(StandardCharsets.UTF_8)));
        byte[] enc = Crypto.encryptBackup(root.toString().getBytes(StandardCharsets.UTF_8), password);
        OutputStream os = c.getContentResolver().openOutputStream(uri);
        if (os == null) throw new Exception("محل ذخیره قابل نوشتن نیست");
        try { os.write(enc); os.flush(); } finally { os.close(); }
        Models.BackupInfo b = new Models.BackupInfo();
        b.createdAt = System.currentTimeMillis(); b.displayName = uri.getLastPathSegment();
        b.records = records; b.version = String.valueOf(VERSION); b.uri = uri.toString();
        db.addBackupMeta(b);
        return "پشتیبان ساخته شد: " + records + " رکورد";
    }

    private static String[] selectedTables(boolean[] groups) {
        boolean core = groups == null || groups.length < 1 || groups[0];
        boolean growth = groups == null || groups.length < 2 || groups[1];
        boolean extras = groups == null || groups.length < 3 || groups[2];
        List<String> t = new ArrayList<String>();
        for (int i = 0; i < TABLES.length; i++) {
            boolean include = i <= 7 ? core : (i <= 13 ? growth : extras);
            if (include) t.add(TABLES[i]);
        }
        return t.toArray(new String[0]);
    }

    /** خواندن و اعتبارسنجی بدون بازیابی. */
    public static JSONObject validate(Context c, Uri uri, char[] password) throws Exception {
        byte[] blob = readAll(c, uri);
        byte[] plain = Crypto.decryptBackup(blob, password);
        JSONObject root = new JSONObject(new String(plain, StandardCharsets.UTF_8));
        if (!"hamrahman".equals(root.optString("app"))) throw new Exception("این فایل متعلق به همراه من نیست");
        if (!"hamrahman-backup-data".equals(root.optString("format"))) throw new Exception("قالب فایل ناشناخته است");
        if (root.optInt("v") != VERSION) throw new Exception("نسخهٔ پشتیبان پشتیبانی نمی‌شود");
        JSONObject tables = root.getJSONObject("tables");
        int present = 0;
        for (String t : TABLES) if (tables.has(t)) present++;
        if (present == 0) throw new Exception("هیچ جدول معتبری در فایل وجود ندارد");
        String check = Crypto.sha256(tables.toString().getBytes(StandardCharsets.UTF_8));
        if (!check.equals(root.optString("checksum"))) throw new Exception("فایل پشتیبان دستکاری شده است");
        int total = 0;
        for (String t : TABLES) total += tables.getJSONArray(t).length();
        if (total != root.optInt("records")) throw new Exception("تعداد رکورد‌ها مطابقت ندارد");
        root.put("_records", total);
        root.put("_created", root.optLong("created"));
        JSONArray settings = tables.getJSONArray("settings");
        for (int i = 0; i < settings.length(); i++) {
            String k = settings.getJSONObject(i).optString("key", "").toLowerCase();
            if (k.contains("api") || k.contains("pass") || k.contains("secret") || k.contains("token"))
                throw new Exception("فایل شامل اطلاعات حساس است");
        }
        return root;
    }

    /** بازیابی کامل در یک تراکنش — در صورت هر خطا، هیچ تغییری باقی نمیماند. */
    public static String restore(Context c, Uri uri, char[] password) throws Exception {
        JSONObject root = validate(c, uri, password);
        JSONObject tables = root.getJSONObject("tables");
        Db db = Db.get(c);
        SQLiteDatabase w = db.w();
        w.beginTransaction();
        try {
            for (String t : TABLES) if (tables.has(t)) w.delete(t, null, null);
            for (String t : TABLES) {
                if (!tables.has(t)) continue;
                JSONArray arr = tables.getJSONArray(t);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    java.util.Iterator<String> it = o.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        Object v = o.get(k);
                        if (v == JSONObject.NULL) cv.putNull(k);
                        else if (v instanceof Number) {
                            double d = ((Number) v).doubleValue();
                            if (d == Math.rint(d)) cv.put(k, (long) d); else cv.put(k, d);
                        } else cv.put(k, String.valueOf(v));
                    }
                    w.insertOrThrow(t, null, cv);
                }
            }
            w.setTransactionSuccessful();
        } finally { w.endTransaction(); }
        int tasks = db.tasks(null, null, "id").size();
        int habits = db.habits(false).size();
        int notes = db.notes(true, null).size();
        int goals = db.goals(false).size();
        return "بازیابی شد: " + tasks + " کار، " + habits + " عادت، " + goals + " هدف، " + notes + " یادداشت";
    }

    // ================= خروجی/وارد کردن JSON =================
    public static void pickExportJson(Activity a) {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "hamrahman-" + PersianDate.dateKey(System.currentTimeMillis()) + ".json");
        a.startActivityForResult(i, REQ_EXPORT_JSON);
    }

    public static void pickImportJson(Activity a) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/json");
        a.startActivityForResult(i, REQ_IMPORT_JSON);
    }

    /** خروجی متنی قابل خواندن —Without کلید API وSecretها. */
    public static String exportJson(Context c, Uri uri, boolean[] groups) throws Exception {
        JSONObject root = collect(c, groups, "hamrahman-json-1.0");
        OutputStream os = c.getContentResolver().openOutputStream(uri);
        if (os == null) throw new Exception("محل ذخیره قابل نوشتن نیست");
        try { os.write(root.toString().getBytes(StandardCharsets.UTF_8)); os.flush(); }
        finally { os.close(); }
        return "خروجی JSON ساخته شد: " + root.optInt("records") + " رکورد";
    }

    public static JSONObject previewJson(Context c, Uri uri) throws Exception {
        byte[] blob = readAll(c, uri);
        JSONObject root = new JSONObject(new String(blob, StandardCharsets.UTF_8));
        if (!"hamrahman".equals(root.optString("app"))) throw new Exception("فایل متعلق به همراه من نیست");
        if (!"hamrahman-json-1.0".equals(root.optString("format"))) throw new Exception("قالب JSON ناشناخته است");
        JSONObject tables = root.getJSONObject("tables");
        int present = 0, total = 0;
        for (String t : TABLES) if (tables.has(t)) { present++; total += tables.getJSONArray(t).length(); }
        if (present == 0) throw new Exception("هیچ جدول معتبری در فایل وجود ندارد");
        if (root.has("records") && root.optInt("records") != total)
            throw new Exception("تعداد رکوردها مطابقت ندارد");
        root.put("_records", total);
        return root;
    }

    /** وارد کردن تراکنشی؛ رکورد تکراری با id موجود نادیده گرفته میشود. */
    public static String importJson(Context c, Uri uri) throws Exception {
        JSONObject root = previewJson(c, uri);
        JSONObject tables = root.getJSONObject("tables");
        Db db = Db.get(c);
        SQLiteDatabase w = db.w();
        w.beginTransaction();
        int added = 0, skipped = 0;
        try {
            for (String t : TABLES) {
                if (!tables.has(t)) continue;
                JSONArray arr = tables.getJSONArray(t);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    java.util.Iterator<String> it = o.keys();
                    while (it.hasNext()) {
                        String k = it.next(); Object v = o.get(k);
                        if (v == JSONObject.NULL) cv.putNull(k);
                        else if (v instanceof Number) {
                            double d = ((Number) v).doubleValue();
                            if (d == Math.rint(d)) cv.put(k, (long) d); else cv.put(k, d);
                        } else cv.put(k, String.valueOf(v));
                    }
                    long result = w.insertWithOnConflict(t, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
                    if (result < 0) skipped++; else added++;
                }
            }
            w.setTransactionSuccessful();
        } finally { w.endTransaction(); }
        return "وارد شد: " + added + " رکورد، " + skipped + " رکورد تکراری نادیده گرفته شد";
    }

    private static JSONObject collect(Context c, boolean[] groups, String format) throws Exception {
        Db db = Db.get(c);
        JSONObject root = new JSONObject();
        root.put("app", "hamrahman"); root.put("format", format); root.put("v", VERSION);
        root.put("created", System.currentTimeMillis());
        JSONObject tables = new JSONObject();
        int records = 0;
        for (String table : selectedTables(groups)) {
            JSONArray arr = new JSONArray();
            Cursor cur;
            if ("settings".equals(table)) {
                List<String> keys = new ArrayList<String>(java.util.Arrays.asList(SAFE_SETTINGS));
                StringBuilder ph = new StringBuilder();
                for (int i = 0; i < keys.size(); i++) ph.append(i == 0 ? "?" : ",?");
                cur = db.r().query("settings", new String[]{"key", "value"}, "key IN (" + ph + ")",
                        keys.toArray(new String[0]), null, null, null);
            } else cur = db.r().query(table, null, null, null, null, null, null);
            try {
                String[] cols = cur.getColumnNames();
                while (cur.moveToNext()) {
                    JSONObject row = new JSONObject();
                    for (String col : cols) {
                        int idx = cur.getColumnIndex(col);
                        switch (cur.getType(idx)) {
                            case 1: row.put(col, cur.getLong(idx)); break;
                            case 2: row.put(col, cur.getDouble(idx)); break;
                            case 0: row.put(col, JSONObject.NULL); break;
                            default: row.put(col, cur.getString(idx));
                        }
                    }
                    arr.put(row); records++;
                }
            } finally { cur.close(); }
            tables.put(table, arr);
        }
        root.put("tables", tables); root.put("records", records);
        return root;
    }

    /** پیشنهاد نام فایل بر اساس تاریخ فایل پشتیبان */
    public static String displayDate(long millis) { return PersianDate.format(millis); }
}
