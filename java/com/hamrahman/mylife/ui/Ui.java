package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.hamrahman.mylife.core.Prefs;

/** سیستم طراحی مشترک — RTL، موبایل-frist، روشن/تاریک. */
public final class Ui {
    public static int BG, CARD, TEXT, MUTED, ACCENT, ACCENT_DARK, OK, WARN, DANGER, LINE, CHIP;
    private static boolean dark;

    private Ui() {}

    public static boolean isDark() { return dark; }

    public static void init(Context c) {
        String t = Prefs.get(c, Prefs.KEY_THEME, "system");
        if ("system".equals(t)) {
            int mask = c.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            dark = mask == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } else dark = "dark".equals(t);
        if (dark) {
            BG = Color.parseColor("#10141C"); CARD = Color.parseColor("#1B2230");
            TEXT = Color.parseColor("#EEF2F8"); MUTED = Color.parseColor("#9AA6B8");
            LINE = Color.parseColor("#2A3446"); CHIP = Color.parseColor("#273244");
        } else {
            BG = Color.parseColor("#F4F6FB"); CARD = Color.WHITE;
            TEXT = Color.parseColor("#1B2434"); MUTED = Color.parseColor("#6B778C");
            LINE = Color.parseColor("#E3E8F0"); CHIP = Color.parseColor("#EEF2F9");
        }
        ACCENT = Color.parseColor("#3F7CF6");
        ACCENT_DARK = Color.parseColor("#2F62D0");
        OK = Color.parseColor("#20A471");
        WARN = Color.parseColor("#E6962A");
        DANGER = Color.parseColor("#E05260");
    }

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    public static void rtl(View v) {
        v.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) rtl(g.getChildAt(i));
        }
    }

    public static void round(View v, int color, float radiusDp, Context c) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(c, radiusDp));
        v.setBackground(gd);
    }

    public static TextView tv(Context c, String text, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        return t;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        round(l, CARD, 16, c);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) l.getLayoutParams();
        lp.bottomMargin = dp(c, 12);
        l.setLayoutParams(lp);
        return l;
    }

    public static Button btn(Context c, String text, int bg) {
        Button b = new Button(c);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        round(b, bg, 12, c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 48));
        lp.topMargin = dp(c, 6);
        b.setLayoutParams(lp);
        return b;
    }

    public static Button ghostBtn(Context c, String text) {
        Button b = btn(c, text, CHIP);
        b.setTextColor(ACCENT);
        return b;
    }

    public static EditText edit(Context c, String hint, boolean multi) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(MUTED);
        e.setTextColor(TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        e.setGravity(Gravity.RIGHT | Gravity.TOP);
        e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if (multi) {
            e.setMinLines(3);
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        }
        round(e, CHIP, 10, c);
        e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 10);
        e.setLayoutParams(lp);
        return e;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return v;
    }

    public static TextView section(Context c, String title) {
        TextView t = tv(c, title, 17, TEXT, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 8);
        t.setLayoutParams(lp);
        return t;
    }

    public static void toast(Context c, String msg) { Toast.makeText(c, msg, Toast.LENGTH_SHORT).show(); }

    /** اسکرول اصلی استاندارد */
    public static ScrollView scroll(Context c) {
        ScrollView s = new ScrollView(c);
        s.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        s.setFillViewport(true);
        return s;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return l;
    }

    public static String percent(int value) { return PersianDateDigits(value + "%"); }

    public static String PersianDateDigits(String s) {
        char[] p = {'۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'};
        char[] a = s.toCharArray();
        for (int i = 0; i < a.length; i++) if (a[i] >= '0' && a[i] <= '9') a[i] = p[a[i] - '0'];
        return new String(a);
    }
}
