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
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.hamrahman.mylife.core.Prefs;

/** سیستم طراحی ۱.۰.۱ — هویت بصری عمیق، آرام و ممتاز؛ RTL و روشن/تاریک یکپارچه. */
public final class Ui {
    public static int BG, BG2, CARD, CARD2, TEXT, MUTED, ACCENT, ACCENT_DARK,
            ACCENT_SOFT, OK, WARN, DANGER, LINE, CHIP, ICON;
    private static boolean dark;

    private Ui() {}

    public static boolean isDark() { return dark; }
    public static int accentSoft() { return ACCENT_SOFT; }

    public static void init(Context c) {
        String t = Prefs.get(c, Prefs.KEY_THEME, "system");
        if ("system".equals(t)) {
            int mask = c.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            dark = mask == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } else dark = "dark".equals(t);
        if (dark) {
            BG = Color.parseColor("#0D1524"); BG2 = Color.parseColor("#111D31");
            CARD = Color.parseColor("#18263E"); CARD2 = Color.parseColor("#1F304D");
            TEXT = Color.parseColor("#EDF3FC"); MUTED = Color.parseColor("#94A5BE");
            LINE = Color.parseColor("#2A3B58"); CHIP = Color.parseColor("#22334F");
            ICON = Color.parseColor("#B9CBE6");
        } else {
            BG = Color.parseColor("#F3F6FB"); BG2 = Color.parseColor("#EAF0F8");
            CARD = Color.parseColor("#FFFFFF"); CARD2 = Color.parseColor("#F7FAFF");
            TEXT = Color.parseColor("#14213A"); MUTED = Color.parseColor("#62738D");
            LINE = Color.parseColor("#DFE7F2"); CHIP = Color.parseColor("#EAF0FA");
            ICON = Color.parseColor("#3C5274");
        }
        ACCENT = Color.parseColor("#2E6BFF");
        ACCENT_DARK = Color.parseColor("#1E4FD1");
        ACCENT_SOFT = dark ? Color.parseColor("#203A68") : Color.parseColor("#DFEAFF");
        OK = Color.parseColor("#12A886");
        WARN = Color.parseColor("#D99528");
        DANGER = Color.parseColor("#D95367");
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

    public static GradientDrawable shape(int color, float radiusDp, Context c) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(c, radiusDp));
        return gd;
    }

    public static GradientDrawable cardShape(Context c) {
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{CARD, CARD2});
        gd.setCornerRadius(dp(c, 20));
        gd.setStroke(Math.max(1, dp(c, 0.6f)), LINE);
        return gd;
    }

    public static void round(View v, int color, float radiusDp, Context c) {
        v.setBackground(shape(color, radiusDp, c));
    }

    public static void gradientBackground(View v, Context c) {
        v.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{BG, BG2}));
    }

    /** انیمیشن ظریف ورود — بدون تأخیر طولانی یا تزئین بیهوده. */
    public static void animate(View v) {
        Animation a = new AnimationSetCompat(260);
        v.startAnimation(a);
    }

    private static class AnimationSetCompat extends android.view.animation.AnimationSet {
        AnimationSetCompat(long duration) {
            super(true);
            AlphaAnimation alpha = new AlphaAnimation(0f, 1f);
            TranslateAnimation move = new TranslateAnimation(0, 0, dpPlaceholder(), 0);
            alpha.setDuration(duration); move.setDuration(duration);
            alpha.setInterpolator(new DecelerateInterpolator());
            move.setInterpolator(new DecelerateInterpolator());
            addAnimation(alpha); addAnimation(move);
        }
        private float dpPlaceholder() { return 10f; }
    }

    public static TextView tv(Context c, String text, float sp, int color, boolean bold) {
        return text(c, text, sp, color, bold, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
    }

    public static TextView text(Context c, String str, float sp, int color, boolean bold, int gravity) {
        TextView t = new TextView(c);
        t.setText(str);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setGravity(gravity);
        return t;
    }

    public static TextView title(Context c, String s) {
        return tv(c, s, 19, TEXT, true);
    }

    public static TextView subtitle(Context c, String s) {
        return tv(c, s, 13, MUTED, false);
    }

    public static TextView caption(Context c, String s) {
        return tv(c, s, 11.5f, MUTED, false);
    }

    /** آیکون یکپارچه با متون یونیکد — بدون وابستگی خارجی. */
    public static TextView icon(Context c, String glyph, int color, float sp) {
        TextView t = text(c, glyph, sp, color, false, Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    public static TextView pill(Context c, String label, int bg, int fg) {
        TextView t = text(c, label, 11.5f, fg, true, Gravity.CENTER);
        round(t, bg, 12, c);
        t.setPadding(dp(c, 10), dp(c, 5), dp(c, 10), dp(c, 5));
        return t;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int p = dp(c, 18);
        l.setPadding(p, p, p, p);
        l.setBackground(cardShape(c));
        if (android.os.Build.VERSION.SDK_INT >= 21) l.setElevation(dp(c, 2));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) l.getLayoutParams();
        lp.bottomMargin = dp(c, 14);
        l.setLayoutParams(lp);
        animate(l);
        return l;
    }

    /** کارت ویژهٔ داشبورد با گرادیان تأکیدی و سلسلهمراتب واضح. */
    public static LinearLayout hero(Context c, String headline, String sub) {
        LinearLayout h = card(c);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TR_BL,
                dark ? new int[]{Color.parseColor("#1B3B72"), Color.parseColor("#152746")}
                        : new int[]{Color.parseColor("#E8F0FF"), Color.parseColor("#F7FAFF")});
        gd.setCornerRadius(dp(c, 22));
        gd.setStroke(1, dark ? Color.parseColor("#2C4F86") : Color.parseColor("#D6E4FA"));
        h.setBackground(gd);
        h.addView(title(c, headline));
        TextView s = subtitle(c, sub);
        s.setPadding(0, dp(c, 4), 0, 0);
        h.addView(s);
        return h;
    }

    public static Button btn(Context c, String textValue, int bg) {
        Button b = new Button(c);
        b.setText(textValue);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        GradientDrawable gd = shape(bg, 14, c);
        b.setBackground(gd);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 50));
        lp.topMargin = dp(c, 8);
        b.setLayoutParams(lp);
        return b;
    }

    public static Button ghostBtn(Context c, String textValue) {
        Button b = btn(c, textValue, CHIP);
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
        round(e, CHIP, 14, c);
        e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 12);
        e.setLayoutParams(lp);
        return e;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return v;
    }

    public static TextView section(Context c, String s) {
        TextView t = title(c, s);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, 10);
        t.setLayoutParams(lp);
        return t;
    }

    public static void toast(Context c, String msg) { Toast.makeText(c, msg, Toast.LENGTH_SHORT).show(); }

    public static ScrollView scroll(Context c) {
        ScrollView s = new ScrollView(c);
        s.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        s.setFillViewport(true);
        gradientBackground(s, c);
        return s;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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
