package com.hamrahman.mylife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Prefs;

/** راهاندازی اولیه — تنها یک بار، PIN اختصاصی مالک. */
public class SetupActivity extends BaseActivity {
    @Override protected boolean skipLock() { return true; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!ready()) return;
        Ui.init(this);
        setTitle("راهاندازی همراه من");
        LinearLayout box = Ui.column(this);
        box.setPadding(Ui.dp(this, 24), Ui.dp(this, 32), Ui.dp(this, 24), Ui.dp(this, 24));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.tv(this, "به همراه من خوش آمدید", 22, Ui.TEXT, true));
        TextView sub = Ui.tv(this, "یک PIN شخصی برای محافظت از اطلاعاتتان بسازید. "
                + "این PIN فقط روی همین دستگاه ذخیره میشود و در پشتیبان گنجانده نمیشود.", 14, Ui.MUTED, false);
        sub.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        sub.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 18));
        card.addView(sub);
        final EditText p1 = Ui.edit(this, "PIN (حداقل ۴ رقم)", false);
        p1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        final EditText p2 = Ui.edit(this, "تکرار PIN", false);
        p2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        card.addView(p1); card.addView(p2);
        Button go = Ui.btn(this, "ساختن PIN و آغاز", Ui.ACCENT);
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String a = p1.getText().toString(), bb = p2.getText().toString();
                if (a.length() < 4) { Ui.toast(SetupActivity.this, "PIN باید حداقل ۴ رقم باشد"); return; }
                if (!a.equals(bb)) { Ui.toast(SetupActivity.this, "دو PIN یکسان نیستند"); return; }
                Crypto.setPin(SetupActivity.this, a);
                Prefs.putBool(SetupActivity.this, Prefs.KEY_PIN_LOCK, true);
                Prefs.putBool(SetupActivity.this, Prefs.KEY_SETUP_DONE, true);
                com.hamrahman.mylife.App.locked = false;
                com.hamrahman.mylife.App.touch();
                startActivity(new Intent(SetupActivity.this, MainActivity.class));
                finish();
            }
        });
        card.addView(go);
        box.addView(card);
        setContentView(box);
        Ui.rtl(box);
    }
}
