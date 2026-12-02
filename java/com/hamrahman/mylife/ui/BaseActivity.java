package com.hamrahman.mylife.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hamrahman.mylife.App;
import com.hamrahman.mylife.R;
import com.hamrahman.mylife.core.Crypto;

/** رفتار مشترک تمام صفحات: RTL، تم اختصاصی، نوار عنوان و قفل خودکار. */
public abstract class BaseActivity extends Activity {
    protected boolean skipLock() { return false; }
    private boolean redirected = false;

    protected boolean ready() { return !isFinishing() && !redirected; }

    @Override protected void onCreate(Bundle b) {
        Ui.init(this);
        setTheme(Ui.isDark() ? R.style.Theme_HamrahMan_Dark : R.style.Theme_HamrahMan);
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

    @Override protected void onResume() {
        super.onResume();
        if (!skipLock() && App.shouldLock(this)) { redirected = true; openLock(); finish(); return; }
        App.touch();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) App.touch();
        return super.dispatchTouchEvent(ev);
    }

    protected void openLock() {
        App.locked = true;
        Intent i = new Intent(this, LockActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    /** نوار عنوان اختصاصی با برند، سلسلهمراتب و بازگشت آیکوندار. */
    protected View appBar(String title, String subtitle) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Ui.CARD);
        bar.setPadding(Ui.dp(this, Ui.SPACE_M), Ui.dp(this, Ui.SPACE_M),
                Ui.dp(this, Ui.SPACE_S), Ui.dp(this, Ui.SPACE_M));
        ImageView brand = Ui.iconView(this, R.drawable.ic_brand, Ui.ACCENT, 24);
        brand.setBackground(Ui.shape(Ui.ACCENT_SOFT, 12, this));
        brand.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        Ui.minTouch(brand, this);
        brand.setContentDescription("نشان همراه من");
        bar.addView(brand);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        texts.setPadding(Ui.dp(this, Ui.SPACE_S), 0, Ui.dp(this, Ui.SPACE_S), 0);
        TextView t = Ui.title(this, title);
        TextView s = Ui.caption(this, subtitle);
        texts.addView(t); texts.addView(s);
        bar.addView(texts);

        ImageView back = Ui.iconView(this, R.drawable.ic_back, Ui.ICON, 22);
        back.setBackground(Ui.shape(Ui.CHIP, 12, this));
        back.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        Ui.minTouch(back, this);
        back.setContentDescription("بازگشت");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        bar.addView(back);
        View line = new View(this);
        line.setBackgroundColor(Ui.LINE);
        return bar;
    }

    /** صفحهٔ استاندارد: نوار عنوان + محتوا + ناوبری اختیاری. */
    protected void setThemedPage(String title, String subtitle, View content, View bottom) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        Ui.gradientBackground(outer, this);
        View bar = appBar(title, subtitle);
        Ui.animate(bar, 0);
        outer.addView(bar);
        outer.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        if (bottom != null) outer.addView(bottom);
        setContentView(outer);
        Ui.rtl(outer);
    }

    /** کامپوننت قدیمی — برای سازگاری با کد موجود نگهداری شده است. */
    protected View header(String title, boolean back) { return appBar(title, "دستیار شخصی همراه من"); }

    protected void setPage(View view) { setThemedPage(getTitle().toString(), "دستیار شخصی همراه من", view, null); }
    protected void setPage(String title, View view) { setTitle(title); setThemedPage(title, "دستیار شخصی همراه من", view, null); }
}
