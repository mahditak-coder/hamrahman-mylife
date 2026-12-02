package com.hamrahman.mylife.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import org.json.JSONObject;

import com.hamrahman.mylife.core.AiClient;
import com.hamrahman.mylife.core.BackupManager;
import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Db;
import com.hamrahman.mylife.core.Models;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.PersianDate;
import com.hamrahman.mylife.core.Prefs;
import com.hamrahman.mylife.core.SettingsGuard;

import java.util.List;

/** تنظیمات امنیت، ظاهر، دستیار و پشتیبان گیری. */
public class SettingsActivity extends BaseActivity {
    private String pendingPassword;
    private boolean pendingIsExport;
    private final boolean[] exportGroups = {true, true, true};
    private LinearLayout root;
    private boolean rendering = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this); setTitle("تنظیمات");
        root = Ui.column(this);
        root.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 24));
        ScrollView s = Ui.scroll(this); s.addView(root);
        setThemedPage("تنظیمات", "امنیت، دسترسی‌ها و پشتیبان", s, null);
        render();
    }

    /** بدون render مجدد در onResume — اسپینر‌ها فراخوانی post-selection دارند و حلقه ایجاد میکنند. */
    @Override protected void onResume() { super.onResume(); }

    private void render() {
        if (root == null || rendering) return;
        rendering = true;
        try {
            root.removeAllViews();
            root.addView(security());
            root.addView(permissionsCard());
            root.addView(visualCard());
            root.addView(appearance());
            root.addView(ai());
            root.addView(backup());
            root.addView(info());
        } finally {
            rendering = false;
        }
    }

    private View security() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.tv(this, "امنیت و قفل", 17, Ui.TEXT, true));
        final CheckBox lock = new CheckBox(this);
        lock.setText("فعالسازی قفل با PIN"); lock.setTextColor(Ui.TEXT);
        lock.setChecked(Prefs.getBool(this, Prefs.KEY_PIN_LOCK, false));
        lock.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(final android.widget.CompoundButton v, final boolean checked) {
                if (!checked) {
                    Prefs.putBool(SettingsActivity.this, Prefs.KEY_PIN_LOCK, false);
                    return;
                }
                new Thread(new Runnable() {
                    public void run() {
                        final boolean has = Crypto.hasPin(SettingsActivity.this);
                        runOnUiThread(new Runnable() {
                            public void run() {
                                if (!has) {
                                    Ui.toast(SettingsActivity.this, "ابتدا PIN بسازید");
                                    v.setChecked(false);
                                    return;
                                }
                                Prefs.putBool(SettingsActivity.this, Prefs.KEY_PIN_LOCK, true);
                                com.hamrahman.mylife.App.locked = true;
                            }
                        });
                    }
                }).start();
            }
        });
        c.addView(lock);
        Button changePin = Ui.ghostBtn(this, "تغییر PIN");
        changePin.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { changePin(); } });
        c.addView(changePin);
        c.addView(Ui.tv(this, "قفل خودکار (دقیقه)", 12, Ui.MUTED, true));
        final String[] mins = {"غیر‌فعال", "۱", "۳", "۵", "۱۰", "۳۰"};
        final int[] vals = {0, 1, 3, 5, 10, 30};
        int sel = 0; int cur = Prefs.getInt(this, Prefs.KEY_AUTO_LOCK, 5);
        for (int i = 0; i < vals.length; i++) if (vals[i] == cur) sel = i;
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, mins);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad); sp.setSelection(sel);
        sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) {
                Prefs.putInt(SettingsActivity.this, Prefs.KEY_AUTO_LOCK, vals[i]);
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        c.addView(sp);
        c.addView(Ui.tv(this, "قفل بیومتریک در صفحهٔ قفل در دسترس است (اگر دستگاه پشتیبانی کند).", 12, Ui.MUTED, false));
        return c;
    }

    private void changePin() {
        final EditText old = Ui.edit(this, "PIN فعلی", false);
        final EditText nw = Ui.edit(this, "PIN جدید", false);
        old.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        nw.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        LinearLayout b = Ui.column(this); b.addView(old); b.addView(nw);
        new AlertDialog.Builder(this).setTitle("تغییر PIN").setView(b)
                .setPositiveButton("ذخیره", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        final String current = old.getText().toString(), next = nw.getText().toString();
                        if (next.length() < 4) { Ui.toast(SettingsActivity.this, "PIN جدید کوتاه است"); return; }
                        new Thread(new Runnable() {
                            public void run() {
                                final boolean valid = Crypto.checkPin(SettingsActivity.this, current);
                                if (valid) Crypto.setPin(SettingsActivity.this, next);
                                runOnUiThread(new Runnable() {
                                    public void run() {
                                        if (!valid) { Ui.toast(SettingsActivity.this, "PIN فعلی نادرست است"); return; }
                                        Ui.toast(SettingsActivity.this, "PIN تغییر یافت");
                                    }
                                });
                            }
                        }).start();
                    }
                }).setNegativeButton("لغو", null).show();
    }

    private View visualCard() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.section(this, "تجربه و جلوه‌ها"));
        String[] keys = {Prefs.KEY_REDUCE_MOTION, Prefs.KEY_POWER_SAVE,
                Prefs.KEY_HARD_DAY, "energy_enabled"};
        String[] labels = {"کاهش حرکت و انیمیشن", "حالت کم‌مصرف (جلوه‌ها متوقف)",
                "حالت روز سخت", "فعالسازی ثبت حال و انرژی"};
        boolean[] defaults = {false, false, false, true};
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            CheckBox cb = new CheckBox(this);
            cb.setText(labels[i]); cb.setTextColor(Ui.TEXT);
            cb.setChecked(Prefs.getBool(this, key, defaults[i]));
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton v, boolean on) {
                    Prefs.putBool(SettingsActivity.this, key, on);
                }
            });
            c.addView(cb);
        }
        c.addView(Ui.caption(this, "موتور بصری محلی است؛ کدی از اینترنت بارگذاری نمی‌شود."));
        return c;
    }

    private View appearance() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.tv(this, "ظاهر", 17, Ui.TEXT, true));
        final String[] labels = {"سیستمی", "روشن", "تاریک"};
        final String[] vals = {"system", "light", "dark"};
        String cur = Prefs.get(this, Prefs.KEY_THEME, "system");
        int sel = 0; for (int i = 0; i < vals.length; i++) if (vals[i].equals(cur)) sel = i;
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, labels);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad); sp.setSelection(sel);
        sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) {
                String stored = Prefs.get(SettingsActivity.this, Prefs.KEY_THEME, "system");
                // اسپینر حتی هنگام مقداردهی اولیه فراخوانی post-selection میرساند.
                if (!SettingsGuard.shouldApplyTheme(stored, vals[i])) return;
                Prefs.put(SettingsActivity.this, Prefs.KEY_THEME, vals[i]);
                Ui.init(SettingsActivity.this);
                recreate();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        c.addView(sp);
        return c;
    }

    private View permissionsCard() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.section(this, "دسترسی‌ها"));
        c.addView(Ui.caption(this, Permissions.statusLine(this)));
        c.addView(Ui.actionButton(this, com.hamrahman.mylife.R.drawable.ic_bell,
                Permissions.notifications(this) ? "اعلان‌ها: فعال" : "اعطای مجوز اعلان",
                Ui.CHIP, Ui.ACCENT, new View.OnClickListener() {
                    public void onClick(View v) {
                        if (Permissions.notifications(SettingsActivity.this)) {
                            Permissions.openNotificationSettings(SettingsActivity.this);
                        } else {
                            Prefs.putBool(SettingsActivity.this, "perm_notif_requested", false);
                            Permissions.requestNotifications(SettingsActivity.this);
                        }
                    }
                }));
        c.addView(Ui.actionButton(this, com.hamrahman.mylife.R.drawable.ic_calendar,
                Permissions.exactAlarms(this) ? "زمان بندی دقیق: فعال" : "تنظیم زمان بندی دقیق",
                Ui.CHIP, Ui.ACCENT, new View.OnClickListener() {
                    public void onClick(View v) { Permissions.openExactAlarmSettings(SettingsActivity.this); }
                }));
        int bio = Permissions.biometric(this);
        c.addView(Ui.actionButton(this, com.hamrahman.mylife.R.drawable.ic_fingerprint,
                bio == 0 ? "بیومتریک: فعال" : "تنظیم اثر انگشت / PIN",
                Ui.CHIP, Ui.ACCENT, new View.OnClickListener() {
                    public void onClick(View v) {
                        if (Permissions.biometric(SettingsActivity.this) == 2)
                            Permissions.openBiometricEnroll(SettingsActivity.this);
                        else Ui.toast(SettingsActivity.this,
                                Permissions.biometricMessage(Permissions.biometric(SettingsActivity.this)));
                    }
                }));
        c.addView(Ui.caption(this, "در صورت رد مجوز، بقیهٔ قابلیت‌ها بدون مشکل کار میکنند."));
        return c;
    }

    private View ai() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.tv(this, "دستیار هوشمند (اختیاری)", 17, Ui.TEXT, true));
        final CheckBox on = new CheckBox(this); on.setText("فعالسازی دستیار");
        on.setTextColor(Ui.TEXT); on.setChecked(Prefs.getBool(this, Prefs.KEY_AI_ENABLED, false));
        on.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                Prefs.putBool(SettingsActivity.this, Prefs.KEY_AI_ENABLED, checked);
            }
        });
        c.addView(on);
        final EditText base = Ui.edit(this, "API Base URL (سازگار با OpenAI)", false);
        base.setText(Prefs.get(this, Prefs.KEY_AI_BASE, ""));
        final EditText model = Ui.edit(this, "نام مدل", false);
        model.setText(Prefs.get(this, Prefs.KEY_AI_MODEL, ""));
        final EditText key = Ui.edit(this, "API Key", false);
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setText(""); key.setHint("در حال بررسی…");
        new Thread(new Runnable() {
            public void run() {
                final boolean has = Crypto.hasApiKey(SettingsActivity.this);
                runOnUiThread(new Runnable() {
                    public void run() { key.setHint(has ? "ذخیره‌شده (برای تغییر وارد کنید)" : "وارد نشده"); }
                });
            }
        }).start();
        final EditText limit = Ui.edit(this, "حداکثر درخواست در روز (۰ = نامحدود)", false);
        limit.setInputType(InputType.TYPE_CLASS_NUMBER);
        limit.setText(String.valueOf(Prefs.getInt(this, "ai_daily_limit", 0)));
        c.addView(base); c.addView(model); c.addView(key); c.addView(limit);
        Button test = Ui.btn(this, "تست اتصال", Ui.ACCENT);
        test.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            Prefs.put(SettingsActivity.this, Prefs.KEY_AI_BASE, base.getText().toString().trim());
            Prefs.put(SettingsActivity.this, Prefs.KEY_AI_MODEL, model.getText().toString().trim());
            String k = key.getText().toString().trim();
            if (k.length() > 0) Crypto.saveApiKey(SettingsActivity.this, k);
            new Thread(new Runnable() { public void run() {
                try { final String r = AiClient.test(SettingsActivity.this);
                    runOnUiThread(new Runnable() { public void run() { Ui.toast(SettingsActivity.this, "اتصال موفق: " + r); } });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() { public void run() { Ui.toast(SettingsActivity.this, "خطا: " + e.getMessage()); } });
                }
            } }).start();
        } });
        c.addView(test);
        Button save = Ui.ghostBtn(this, "ذخیرهٔ تنظیمات اتصال");
        save.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            Prefs.put(SettingsActivity.this, Prefs.KEY_AI_BASE, base.getText().toString().trim());
            Prefs.put(SettingsActivity.this, Prefs.KEY_AI_MODEL, model.getText().toString().trim());
            String k = key.getText().toString().trim();
            if (k.length() > 0) Crypto.saveApiKey(SettingsActivity.this, k);
            try { Prefs.putInt(SettingsActivity.this, "ai_daily_limit", Integer.parseInt(limit.getText().toString().trim())); }
            catch (Exception ignored) {}
            Ui.toast(SettingsActivity.this, "ذخیره شد");
        } });
        c.addView(save);
        c.addView(Ui.tv(this, "کلید در Android Keystore رمزگذاری میشود و در پشتیبان ذخیره نمی‌شود.", 12, Ui.MUTED, false));
        return c;
    }

    private View backup() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.tv(this, "پشتیبان گیری و بازیابی", 17, Ui.TEXT, true));
        String[] gl = {" اطلاعات هسته", " رشد و روابط", " مالی و تکمیلی"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            CheckBox cb = new CheckBox(this);
            cb.setText("انتخاب بخش:" + gl[i]); cb.setTextColor(Ui.TEXT);
            cb.setChecked(exportGroups[idx]);
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton v, boolean on) { exportGroups[idx] = on; }
            });
            c.addView(cb);
        }
        Button exp = Ui.btn(this, "ساخت پشتیبان", Ui.ACCENT);
        exp.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            askPassword(true);
        } });
        c.addView(exp);
        Button imp = Ui.btn(this, "بازیابی از پشتیبان", Ui.OK);
        imp.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            askPassword(false);
        } });
        c.addView(imp);
        Button expJson = Ui.ghostBtn(this, "خروجی JSON (قابل خواندن)");
        expJson.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            BackupManager.pickExportJson(SettingsActivity.this);
        } });
        c.addView(expJson);
        Button impJson = Ui.ghostBtn(this, "وارد کردن JSON با پیشنمایش");
        impJson.setOnClickListener(new View.OnClickListener() { public void onClick(View v) {
            BackupManager.pickImportJson(SettingsActivity.this);
        } });
        c.addView(impJson);
        List<Models.BackupInfo> list = Db.get(this).backups();
        if (list.isEmpty()) c.addView(Ui.tv(this, "هنوز پشتیبانی ساخته نشده است", 13, Ui.MUTED, false));
        for (final Models.BackupInfo b : list) {
            c.addView(Ui.tv(this, BackupManager.displayDate(b.createdAt) + "  ·  " + b.records + " رکورد  ·  نسخه " + b.version,
                    12, Ui.MUTED, false));
        }
        c.addView(Ui.tv(this, "فایل پشتیبان رمزگذاری است و پس از حذف و نصب مجدد قابل بازیابی است.", 12, Ui.MUTED, false));
        return c;
    }

    private void askPassword(final boolean isExport) {
        final EditText e = Ui.edit(this, "رمز پشتیبان (حداقل ۶ کاراکتر)", false);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle(isExport ? "رمز پشتیبان" : "رمز بازیابی")
                .setMessage("این رمز فقط شما میدانید و در فایل ذخیره نمی‌شود. بدون آن بازیابی ممکن نیست.")
                .setView(e)
                .setPositiveButton("ادامه", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int i) {
                        String p = e.getText().toString();
                        if (p.length() < 6) { Ui.toast(SettingsActivity.this, "رمز باید حداقل ۶ کاراکتر باشد"); return; }
                        pendingPassword = p; pendingIsExport = isExport;
                        if (isExport) BackupManager.pickExport(SettingsActivity.this);
                        else BackupManager.pickImport(SettingsActivity.this);
                    }
                }).setNegativeButton("لغو", null).show();
    }

    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        render();
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (req == BackupManager.REQ_EXPORT) {
                String r = BackupManager.exportTo(this, uri, pendingPassword.toCharArray(), exportGroups);
                Ui.toast(this, r);
            } else if (req == BackupManager.REQ_IMPORT) {
                BackupManager.validate(this, uri, pendingPassword.toCharArray());
                final Uri target = uri;
                new AlertDialog.Builder(this).setTitle("تأیید بازیابی")
                        .setMessage("جدولهای موجود در فایل پشتیبان جایگزین میشوند. ادامه؟")
                        .setPositiveButton("بازیابی", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) {
                                try {
                                    String r = BackupManager.restore(SettingsActivity.this, target, pendingPassword.toCharArray());
                                    Ui.toast(SettingsActivity.this, r); render();
                                } catch (Exception ex) { Ui.toast(SettingsActivity.this, "بازیابی ناموفق: " + ex.getMessage()); }
                            }
                        }).setNegativeButton("لغو", null).show();
            } else if (req == BackupManager.REQ_EXPORT_JSON) {
                String r = BackupManager.exportJson(this, uri, exportGroups);
                Ui.toast(this, r);
            } else if (req == BackupManager.REQ_IMPORT_JSON) {
                final JSONObject preview = BackupManager.previewJson(this, uri);
                final Uri target = uri;
                new AlertDialog.Builder(this).setTitle("پیشنمایش وارد کردن JSON")
                        .setMessage("تعداد رکوردها: " + Ui.PersianDateDigits(
                                String.valueOf(preview.optInt("_records")))
                                + "\nرکوردهای تکراری نادیدهگرفته میشوند.")
                        .setPositiveButton("وارد کردن", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) {
                                try {
                                    String r = BackupManager.importJson(SettingsActivity.this, target);
                                    Ui.toast(SettingsActivity.this, r); render();
                                } catch (Exception ex) {
                                    Ui.toast(SettingsActivity.this, "وارد کردن ناموفق: " + ex.getMessage());
                                }
                            }
                        }).setNegativeButton("لغو", null).show();
            }
        } catch (Exception e) {
            Ui.toast(this, (pendingIsExport ? "ساخت پشتیبان" : "بررسی پشتیبان") + " ناموفق: " + e.getMessage());
        } finally {
            pendingPassword = null;
        }
    }

    private View info() {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.tv(this, "همراه من", 17, Ui.TEXT, true));
        c.addView(Ui.tv(this, "دستیار شخصی آفلاین — نسخه ۲.۴.۰", 13, Ui.MUTED, false));
        c.addView(Ui.tv(this, "تمام اطلاعات در فضای خصوصی همین دستگاه نگهداری میشود.", 12, Ui.MUTED, false));
        c.addView(Ui.tv(this, "هیچ حساب کاربری، سرور اجباری یا ارسال خودکار داده وجود ندارد.", 12, Ui.MUTED, false));
        return c;
    }
}
