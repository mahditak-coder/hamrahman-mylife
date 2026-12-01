package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.Prefs;

/** راهاندازی اولیه: توضیح دسترسی‌ها، سپس ساخت PIN اختصاصی مالک. */
public class SetupActivity extends BaseActivity {
    private TextView permStatus;
    @Override protected boolean skipLock() { return true; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("راهاندازی همراه من");
        LinearLayout box = Ui.column(this);
        box.addView(new VisualView(this, "settings", 90));
        box.setPadding(Ui.dp(this, 22), Ui.dp(this, 16), Ui.dp(this, 22), Ui.dp(this, 24));

        LinearLayout card = Ui.card(this);
        card.addView(Ui.iconView(this, com.hamrahman.mylife.R.drawable.ic_brand, Ui.ACCENT, 44));
        card.addView(Ui.title(this, "به همراه من خوش آمدید"));
        TextView sub = Ui.subtitle(this, "دستیار شخصی شما بر روی همین دستگاه. "
                + "هیچ حساب کاربری و سرور اجباری وجود ندارد.");
        sub.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
        card.addView(sub);

        card.addView(Ui.section(this, "دسترسی‌های موردنیاز"));
        permStatus = Ui.caption(this, "");
        card.addView(permStatus);
        if (Build.VERSION.SDK_INT >= 33) {
            Button n = Ui.ghostBtn(this, "فعالسازی اعلان‌ها");
            n.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Prefs.putBool(SetupActivity.this, "perm_notif_requested", false);
                    Permissions.requestNotifications(SetupActivity.this);
                }
            });
            card.addView(n);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            Button a = Ui.ghostBtn(this, "تنظیم زمان بندی دقیق یادآور‌ها");
            a.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { Permissions.openExactAlarmSettings(SetupActivity.this); }
            });
            card.addView(a);
        }
        card.addView(Ui.caption(this, "در صورت رد دسترسی، بقیهٔ قابلیت‌ها آفلاین کار میکنند."));
        updatePermStatus();

        final EditText p1 = Ui.edit(this, "PIN (حداقل ۴ رقم)", false);
        p1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        final EditText p2 = Ui.edit(this, "تکرار PIN", false);
        p2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        card.addView(p1); card.addView(p2);
        Button go = Ui.btn(this, "ساختن PIN و آغاز", Ui.ACCENT);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final String a = p1.getText().toString(), bb = p2.getText().toString();
                if (a.length() < 4) { Ui.toast(SetupActivity.this, "PIN باید حداقل ۴ رقم باشد"); return; }
                if (!a.equals(bb)) { Ui.toast(SetupActivity.this, "دو PIN یکسان نیستند"); return; }
                new Thread(new Runnable() {
                    public void run() {
                        Crypto.setPin(SetupActivity.this, a);
                        runOnUiThread(new Runnable() {
                            public void run() {
                                Prefs.putBool(SetupActivity.this, Prefs.KEY_PIN_LOCK, true);
                                Prefs.putBool(SetupActivity.this, Prefs.KEY_SETUP_DONE, true);
                                com.hamrahman.mylife.App.locked = false;
                                com.hamrahman.mylife.App.touch();
                                startActivity(new Intent(SetupActivity.this, MainActivity.class));
                                finish();
                            }
                        });
                    }
                }).start();
            }
        });
        card.addView(go);
        box.addView(card);
        setContentView(box);
        Ui.rtl(box);
    }

    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        super.onRequestPermissionsResult(req, perms, results);
        updatePermStatus();
    }

    @Override protected void onResume() {
        super.onResume();
        updatePermStatus();
    }

    private void updatePermStatus() {
        if (permStatus != null) permStatus.setText(Permissions.statusLine(this));
    }
}
