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

    /** یک صفحهٔ استاندارد با عنوان و دکمهٔ بازگشت */
    protected View header(String title, boolean back) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Ui.CARD);
        bar.setPadding(Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14));
        if (back) {
            ImageButton ib = new ImageButton(this);
            ib.setImageResource(android.R.drawable.ic_media_previous);
            ib.setBackgroundColor(Color.TRANSPARENT);
            ib.setColorFilter(Ui.ACCENT);
            ib.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
            ib.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { finish(); }
            });
            bar.addView(ib);
        }
        TextView t = Ui.tv(this, title, 19, Ui.TEXT, true);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        t.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        bar.addView(t);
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
