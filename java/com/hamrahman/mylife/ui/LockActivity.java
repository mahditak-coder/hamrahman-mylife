package com.hamrahman.mylife.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.App;
import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Permissions;
import com.hamrahman.mylife.core.Prefs;

import java.util.concurrent.Executor;

/** قفل برنامه: PIN و بیومتریک واقعی با Android BiometricPrompt.
 *  هیچ مسیر دیگری جز تأیید معتبر، قفل را باز نمیکند. */
public class LockActivity extends BaseActivity {
    private CancellationSignal bioSignal;
    private boolean authenticating = false;

    @Override protected boolean skipLock() { return true; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("قفل همراه من");
        LinearLayout box = Ui.column(this);
        box.addView(new VisualView(this, "settings", 90));
        box.setPadding(Ui.dp(this, 24), Ui.dp(this, 20), Ui.dp(this, 24), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.iconView(this, com.hamrahman.mylife.R.drawable.ic_lock, Ui.ACCENT, 44));
        TextView h = Ui.title(this, "همراه من");
        h.setPadding(0, Ui.dp(this, 10), 0, 0);
        card.addView(h);
        TextView sub = Ui.subtitle(this, "برای دیدن اطلاعاتتان هویت خود را تأیید کنید");
        card.addView(sub);
        final EditText pin = Ui.edit(this, "PIN", false);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        card.addView(pin);
        Button open = Ui.btn(this, "باز کردن با PIN", Ui.ACCENT);
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { unlock(pin.getText().toString()); }
        });
        card.addView(open);
        final int bio = Permissions.biometric(this);
        TextView status = Ui.caption(this, Permissions.biometricMessage(bio));
        status.setPadding(0, Ui.dp(this, 10), 0, 0);
        card.addView(status);
        if (bio == 0) {
            Button bioBtn = Ui.ghostBtn(this, "ورود با اثر انگشت / چهره");
            bioBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { tryBiometric(); }
            });
            card.addView(bioBtn);
        }
        Button help = Ui.ghostBtn(this, "راهنمای دسترسی‌ها");
        help.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { Permissions.openAppSettings(LockActivity.this); }
        });
        card.addView(help);
        box.addView(card);
        setContentView(box);
        Ui.rtl(box);
    }

    @Override protected void onPause() {
        if (bioSignal != null) { bioSignal.cancel(); bioSignal = null; }
        authenticating = false;
        super.onPause();
    }

    private void unlock(String pin) {
        if (Crypto.checkPin(this, pin)) {
            granted();
        } else {
            Ui.toast(this, "PIN نادرست است");
        }
    }

    /** تن‌ها مسیر باز کردن قفل — یا PIN درست یا موفقیت BiometricPrompt. */
    private void granted() {
        App.locked = false;
        App.touch();
        Prefs.put(getApplicationContext(), Prefs.KEY_LAST_UNLOCK,
                String.valueOf(System.currentTimeMillis()));
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void tryBiometric() {
        if (Build.VERSION.SDK_INT < 28 || Permissions.biometric(this) != 0 || authenticating) {
            Ui.toast(this, Permissions.biometricMessage(Permissions.biometric(this)));
            return;
        }
        final Executor ex = new Executor() {
            public void execute(Runnable r) { r.run(); }
        };
        try {
            authenticating = true;
            android.hardware.biometrics.BiometricPrompt prompt =
                    new android.hardware.biometrics.BiometricPrompt.Builder(this)
                            .setTitle("همراه من")
                            .setSubtitle("تأیید هویت برای باز کردن")
                            .setNegativeButton("استفاده از PIN", ex, new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface d, int i) { d.dismiss(); }
                            })
                            .setAllowedAuthenticators(
                                    android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG
                                            | android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK)
                            .build();
            bioSignal = new CancellationSignal();
            prompt.authenticate(bioSignal, ex,
                    new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                        @Override public void onAuthenticationSucceeded(
                                android.hardware.biometrics.BiometricPrompt.AuthenticationResult r) {
                            new Handler(getMainLooper()).post(new Runnable() {
                                public void run() { granted(); }
                            });
                        }
                        @Override public void onAuthenticationFailed() {
                            new Handler(getMainLooper()).post(new Runnable() {
                                public void run() {
                                    authenticating = false;
                                    Ui.toast(LockActivity.this, "تشخیص هویت ناموفق بود — دوباره تلاش کنید");
                                }
                            });
                        }
                        @Override public void onAuthenticationError(int code, CharSequence message) {
                            new Handler(getMainLooper()).post(new Runnable() {
                                public void run() {
                                    authenticating = false;
                                    String m = code == android.hardware.biometrics.BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS
                                            ? "اثر انگشتی ثبت نشده است — از PIN استفاده کنید"
                                            : "احراز هویت متوقف شد — از PIN استفاده کنید";
                                    Ui.toast(LockActivity.this, m);
                                }
                            });
                        }
                    });
        } catch (Exception e) {
            authenticating = false;
            Ui.toast(this, "بیومتریک در دسترس نیست — از PIN استفاده کنید");
        }
    }
}
