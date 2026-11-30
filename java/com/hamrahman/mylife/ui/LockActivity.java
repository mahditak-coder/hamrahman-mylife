package com.hamrahman.mylife.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.App;
import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Prefs;

import java.util.concurrent.Executor;

/** قفل برنامه: PIN و (در صورت موجود بودن) بیومتریک دستگاه. */
public class LockActivity extends BaseActivity {
    @Override protected boolean skipLock() { return true; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("قفل همراه من");
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 24), Ui.dp(this, 48), Ui.dp(this, 24), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.tv(this, "همراه من", 26, Ui.TEXT, true));
        TextView sub = Ui.tv(this, "برای دیدن اطلاعاتتان PIN را وارد کنید", 14, Ui.MUTED, false);
        sub.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 18));
        card.addView(sub);
        final EditText pin = Ui.edit(this, "PIN", false);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        card.addView(pin);
        Button open = Ui.btn(this, "باز کردن", Ui.ACCENT);
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { unlock(pin.getText().toString()); }
        });
        card.addView(open);
        if (Build.VERSION.SDK_INT >= 28) {
            Button bio = Ui.ghostBtn(this, "ورود با اثر انگشت / چهره");
            bio.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { tryBiometric(); }
            });
            card.addView(bio);
        }
        box.addView(card);
        setContentView(box);
        Ui.rtl(box);
    }

    private void unlock(String pin) {
        if (Crypto.checkPin(this, pin)) {
            App.locked = false;
            App.touch();
            Prefs.put(getApplicationContext(), Prefs.KEY_LAST_UNLOCK, String.valueOf(System.currentTimeMillis()));
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Ui.toast(this, "PIN نادرست است");
        }
    }

    private void tryBiometric() {
        if (Build.VERSION.SDK_INT < 28) return;
        try {
            final android.hardware.biometrics.BiometricPrompt prompt =
                    new android.hardware.biometrics.BiometricPrompt.Builder(this)
                            .setTitle("همراه من")
                            .setSubtitle("تأیید هویت برای باز کردن")
                            .setNegativeButton("استفاده از PIN", new Executor() {
                                public void execute(Runnable r) { r.run(); }
                            }, new android.content.DialogInterface.OnClickListener() {
                                public void onClick(android.content.DialogInterface d, int i) { d.dismiss(); }
                            })
                            .build();
            Executor ex = new Executor() { public void execute(Runnable r) { r.run(); } };
            prompt.authenticate(new android.os.CancellationSignal(), ex,
                    new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                        @Override public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult r) {
                            new Handler(getMainLooper()).post(new Runnable() {
                                public void run() {
                                    App.locked = false; App.touch();
                                    startActivity(new Intent(LockActivity.this, MainActivity.class));
                                    finish();
                                }
                            });
                        }
                        @Override public void onAuthenticationError(int e, CharSequence m) {
                            Ui.toast(LockActivity.this, "تشخیص هویت ناموفق بود");
                        }
                    });
        } catch (Exception e) {
            Ui.toast(this, "بیومتریک در این دستگاه در دسترس نیست");
        }
    }
}
