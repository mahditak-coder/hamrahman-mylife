package com.hamrahman.mylife.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.App;
import com.hamrahman.mylife.core.Crypto;
import com.hamrahman.mylife.core.Prefs;

/** رفتار مشترک صفحات: RTL، تم، قفل خودکار، نوار عنوان. */
public abstract class BaseActivity extends Activity {
    protected LinearLayout content;

    protected boolean skipLock() { return false; }
    private boolean redirected = false;

    /** پس از super.onCreate فراخوانی میشود؛ اگر هدایت به قفل/راهاندازی انجام شد، نباید ادامه داد. */
    protected boolean ready() { return !isFinishing() && !redirected; }

    @Override
    protected void onCreate(Bundle b) {
        Ui.init(this);
        if (Ui.isDark()) setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(b);
        if (!Crypto.hasPin(this) && !(this instanceof SetupActivity)) {
            redirected = true;
            startActivity(new Intent(this, SetupActivity.class));
            finish();
            return;
        }
        if (!skipLock() && App.shouldLock(this)) {
            redirected = true;
            openLock();
            finish();
            return;
        }
        App.touch();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!skipLock() && App.shouldLock(this)) { redirected = true; openLock(); finish(); return; }
        App.touch();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) App.touch();
        return super.dispatchTouchEvent(ev);
    }

    protected void openLock() {
        App.locked = true;
        Intent i = new Intent(this, LockActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    /** نوار عنوان با هویت بصری یکپارچه — آیکن، عنوان، توضیح و بازگشت. */
    protected View header(String title, boolean back) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Ui.CARD);
        bar.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14));
        TextView glyph = Ui.icon(this, "◈", Ui.ACCENT, 22);
        glyph.setBackground(Ui.shape(Ui.ACCENT_SOFT, 12, this));
        glyph.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        bar.addView(glyph);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        texts.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        TextView t = Ui.title(this, title);
        TextView s = Ui.caption(this, "دستیار شخصی همراه من");
        texts.addView(t); texts.addView(s);
        bar.addView(texts);

        if (back) {
            TextView arrow = Ui.icon(this, "‹", Ui.ACCENT, 28);
            arrow.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
            arrow.setBackground(Ui.shape(Ui.CHIP, 12, this));
            arrow.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { finish(); }
            });
            bar.addView(arrow);
        }
        View line = new View(this);
        line.setBackgroundColor(Ui.LINE);
        return bar;
    }

    protected void setPage(View view) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(Ui.BG);
        outer.addView(header(getTitle().toString(), true));
        outer.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(outer);
        Ui.rtl(outer);
    }

    protected void setPage(String title, View view) {
        setTitle(title);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(Ui.BG);
        outer.addView(header(title, true));
        outer.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(outer);
        Ui.rtl(outer);
    }
}
