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
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.hamrahman.mylife.core.DesignTokens;
import com.hamrahman.mylife.core.Prefs;

/**
 * Design System «همراه من» 1.0.2 — اختصاصی، ممتاز و آرام.
 * تمام صفحات از همین توکن‌ها و کامپوننت‌ها استفاده میکنند.
 */
public final class Ui {
    public static int BG, BG2, CARD, CARD2, TEXT, MUTED, ACCENT, ACCENT_DARK,
            ACCENT_SOFT, DEEP, DEEP2, OK, WARN, DANGER, LINE, CHIP, ICON, GLASS, GLASS_STROKE;
    public static final int SPACE_XS = DesignTokens.SPACE_XS, SPACE_S = DesignTokens.SPACE_S,
            SPACE_M = DesignTokens.SPACE_M, SPACE_L = DesignTokens.SPACE_L,
            SPACE_XL = DesignTokens.SPACE_XL;
    private static boolean dark;

    private Ui() {}

    public static boolean isDark() { return dark; }

    /** دو تم کاملاً مجزا — تاریک صرفاً سیاهشدهٔ روشن نیست. */
    public static void init(Context c) {
        String t = Prefs.get(c, Prefs.KEY_THEME, "system");
        if ("system".equals(t)) {
            int mask = c.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            dark = mask == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } else dark = "dark".equals(t);
        if (dark) {
            BG = color(DesignTokens.DARK_BG); BG2 = color(DesignTokens.DARK_BG2);
            CARD = color(DesignTokens.DARK_CARD); CARD2 = color(DesignTokens.DARK_CARD2);
            TEXT = color(DesignTokens.DARK_TEXT); MUTED = color(DesignTokens.DARK_MUTED);
            LINE = color(DesignTokens.DARK_LINE); CHIP = color(DesignTokens.DARK_CHIP); ICON = color(DesignTokens.DARK_MUTED);
            ACCENT = color(DesignTokens.DARK_ACCENT); ACCENT_DARK = color(DesignTokens.DARK_ACCENT);
            ACCENT_SOFT = color(DesignTokens.DARK_CHIP); DEEP = color(DesignTokens.DARK_BG2); DEEP2 = color(DesignTokens.DARK_CARD2);
            OK = color(DesignTokens.DARK_OK); WARN = color(DesignTokens.DARK_WARN); DANGER = color(DesignTokens.DARK_DANGER);
            GLASS = alpha(CARD, DesignTokens.GLASS_ALPHA_DARK);
            GLASS_STROKE = Color.argb(48, 220, 235, 255);
        } else {
            BG = color(DesignTokens.LIGHT_BG); BG2 = color(DesignTokens.LIGHT_BG2);
            CARD = color(DesignTokens.LIGHT_CARD); CARD2 = color(DesignTokens.LIGHT_CARD2);
            TEXT = color(DesignTokens.LIGHT_TEXT); MUTED = color(DesignTokens.LIGHT_MUTED);
            LINE = color(DesignTokens.LIGHT_LINE); CHIP = color(DesignTokens.LIGHT_CHIP); ICON = color(DesignTokens.LIGHT_MUTED);
            ACCENT = color(DesignTokens.LIGHT_ACCENT); ACCENT_DARK = color(DesignTokens.LIGHT_ACCENT);
            ACCENT_SOFT = color(DesignTokens.LIGHT_CHIP); DEEP = color(DesignTokens.LIGHT_BG2); DEEP2 = color(DesignTokens.LIGHT_LINE);
            OK = color(DesignTokens.LIGHT_OK); WARN = color(DesignTokens.LIGHT_WARN); DANGER = color(DesignTokens.LIGHT_DANGER);
            GLASS = alpha(CARD, DesignTokens.GLASS_ALPHA_LIGHT);
            GLASS_STROKE = Color.argb(60, 255, 255, 255);
        }
    }

    private static int color(String hex) { return Color.parseColor(hex); }

    private static int alpha(int color, float factor) {
        return Color.argb(Math.round(255 * factor), Color.red(color), Color.green(color), Color.blue(color));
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
        gd.setCornerRadius(dp(c, 22));
        gd.setStroke(Math.max(1, dp(c, 0.6f)), LINE);
        return gd;
    }

    /** حداقل هدف لمسی 48dp برای عناصر عملیاتی. */
    public static void minTouch(View v, Context c) {
        v.setMinimumWidth(dp(c, 48));
        v.setMinimumHeight(dp(c, 48));
    }

    public static void round(View v, int color, float radiusDp, Context c) {
        v.setBackground(shape(color, radiusDp, c));
    }

    public static void gradientBackground(View v, Context c) {
        v.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{BG, BG2}));
    }

    /** انیمیشن ورود کوتاه و ملایم — بدون تأخیر یا تزئین اضافی. */
    public static void animate(View v, int delayMs) {
        if (Prefs.getBool(v.getContext(), Prefs.KEY_REDUCE_MOTION, false)
                || Prefs.getBool(v.getContext(), "power_save", false)) return;
        AnimationSet set = new AnimationSet(true);
        AlphaAnimation alpha = new AlphaAnimation(0f, 1f);
        TranslateAnimation move = new TranslateAnimation(0, 0, dp(v.getContext(), 8), 0);
        alpha.setDuration(220); move.setDuration(220);
        alpha.setStartOffset(delayMs); move.setStartOffset(delayMs);
        alpha.setInterpolator(new DecelerateInterpolator());
        move.setInterpolator(new DecelerateInterpolator());
        set.addAnimation(alpha); set.addAnimation(move);
        v.startAnimation(set);
    }

    public static void animate(View v) { animate(v, 0); }

    public static TextView tv(Context c, String value, float sp, int color, boolean bold) {
        return text(c, value, sp, color, bold, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
    }

    private static Typeface regularFont, boldFont;

    /** فونت فارسی محلی و مجاز (Noto Naskh Arabic، SIL OFL 1.1) — هماهنگ با WebView. */
    public static Typeface font(Context c, boolean bold) {
        if (boldFont == null || regularFont == null) {
            try {
                regularFont = Typeface.createFromAsset(c.getAssets(), "fonts/NotoNaskhArabicUI-Regular.ttf");
                boldFont = Typeface.createFromAsset(c.getAssets(), "fonts/NotoNaskhArabicUI-Bold.ttf");
            } catch (Exception e) {
                regularFont = Typeface.DEFAULT; boldFont = Typeface.DEFAULT_BOLD;
            }
        }
        return bold ? boldFont : regularFont;
    }

    public static TextView text(Context c, String value, float sp, int color,
                                boolean bold, int gravity) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(font(c, bold), Typeface.NORMAL);
        t.setLineSpacing(0, 1.15f);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setGravity(gravity);
        return t;
    }

    public static TextView title(Context c, String value) { return tv(c, value, DesignTokens.TYPE_TITLE, TEXT, true); }
    public static TextView subtitle(Context c, String value) { return tv(c, value, DesignTokens.TYPE_BODY, MUTED, false); }
    public static TextView caption(Context c, String value) { return tv(c, value, DesignTokens.TYPE_CAPTION, MUTED, false); }
    public static TextView display(Context c, String value) { return tv(c, value, DesignTokens.TYPE_DISPLAY, TEXT, true); }
    public static TextView body(Context c, String value) { return tv(c, value, DesignTokens.TYPE_BODY, TEXT, false); }

    /** آیکون برداری یکپارچه — بدون ایموجی یا کاراکتر نامتجانس. */
    public static ImageView iconView(Context c, int resId, int color, int sizeDp) {
        ImageView iv = new ImageView(c);
        iv.setImageResource(resId);
        iv.setContentDescription(c.getString(com.hamrahman.mylife.R.string.app_name));
        iv.setColorFilter(color);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return iv;
    }

    public static TextView icon(Context c, String glyph, int color, float sp) {
        return text(c, glyph, sp, color, false, Gravity.CENTER);
    }

    public static TextView pill(Context c, String label, int bg, int fg) {
        TextView t = text(c, label, 11.5f, fg, true, Gravity.CENTER);
        round(t, bg, 12, c);
        t.setPadding(dp(c, 10), dp(c, 5), dp(c, 10), dp(c, 5));
        return t;
    }

    public static View spacer(Context c, int dpSize) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, dpSize)));
        return v;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return l;
    }

    /** کارت استاندارد با هویت بصری یکپارچه — فشرده و اطلاعاتمحور. */
    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int p = dp(c, SPACE_M + 4);
        l.setPadding(p, p, p, p);
        l.setBackground(cardShape(c));
        if (android.os.Build.VERSION.SDK_INT >= 21) l.setElevation(dp(c, 2));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) l.getLayoutParams();
        lp.bottomMargin = dp(c, SPACE_M);
        l.setLayoutParams(lp);
        return l;
    }

    /** کارت شیشهای واقعی: نیمهشفاف، حاشیهٔ روشن، گوشههای نرم و عمق کنترلشده. */
    public static LinearLayout glass(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int p = dp(c, SPACE_M + 4);
        l.setPadding(p, p, p, p);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{GLASS, dark ? Color.argb(150, 20, 40, 78) : Color.argb(185, 245, 249, 255)});
        gd.setCornerRadius(dp(c, 24));
        gd.setStroke(Math.max(1, dp(c, 0.8f)), GLASS_STROKE);
        l.setBackground(gd);
        if (android.os.Build.VERSION.SDK_INT >= 21) l.setElevation(dp(c, 4));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) l.getLayoutParams();
        lp.bottomMargin = dp(c, SPACE_M);
        l.setLayoutParams(lp);
        return l;
    }

    /** کارت emphasized با گرادیان عمیق و خط تأکید — مخصوص داشبورد. */
    public static LinearLayout featureCard(Context c) {
        LinearLayout l = card(c);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TR_BL,
                dark ? new int[]{DEEP2, DEEP} : new int[]{DEEP, DEEP2});
        gd.setCornerRadius(dp(c, 24));
        l.setBackground(gd);
        for (int i = 0; i < l.getChildCount(); i++) {
            if (l.getChildAt(i) instanceof TextView) ((TextView) l.getChildAt(i)).setTextColor(Color.WHITE);
        }
        return l;
    }

    public static LinearLayout hero(Context c, String headline, String sub) {
        LinearLayout h = featureCard(c);
        TextView head = display(c, headline);
        head.setTextColor(Color.WHITE);
        h.addView(head);
        TextView s = text(c, sub, 13, dark ? color("#BFD0EA") : color("#C9D8F2"),
                false, Gravity.RIGHT);
        s.setPadding(0, dp(c, 4), 0, 0);
        h.addView(s);
        return h;
    }

    /** آیتم شاخص: عدد بزرگ + برچسب کوچک. */
    public static LinearLayout metric(Context c, String label, String value, int valueColor) {
        LinearLayout m = new LinearLayout(c);
        m.setOrientation(LinearLayout.VERTICAL);
        m.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView v = text(c, value, 22, valueColor, true, Gravity.CENTER);
        TextView l = text(c, label, 11, MUTED, false, Gravity.CENTER);
        m.addView(v); m.addView(l);
        return m;
    }

    /** حالت خالی طراحی شده — آیکون، عنوان و توضیح قابل اقدام. */
    public static LinearLayout emptyState(Context c, int iconRes, String headline, String hint) {
        LinearLayout e = new LinearLayout(c);
        e.setOrientation(LinearLayout.VERTICAL);
        e.setGravity(Gravity.CENTER);
        e.setPadding(dp(c, 12), dp(c, 28), dp(c, 12), dp(c, 28));
        ImageView iv = iconView(c, iconRes, ICON, 34);
        iv.setAlpha(0.7f);
        e.addView(iv);
        TextView h = text(c, headline, 15, TEXT, true, Gravity.CENTER);
        h.setPadding(0, dp(c, 10), 0, 0);
        e.addView(h);
        TextView s = text(c, hint, 12, MUTED, false, Gravity.CENTER);
        s.setPadding(0, dp(c, 4), 0, 0);
        e.addView(s);
        return e;
    }

    public static Button btn(Context c, String label, int bg) {
        Button b = new Button(c);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(shape(bg, 16, c));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 52));
        lp.topMargin = dp(c, SPACE_S);
        b.setLayoutParams(lp);
        return b;
    }

    public static Button ghostBtn(Context c, String label) {
        Button b = btn(c, label, CHIP);
        b.setTextColor(ACCENT);
        return b;
    }

    /** دکمهٔ آیکوندار کوچک — اندازه لمسی استاندارد ۴۸dp. */
    public static LinearLayout iconButton(Context c, int iconRes, String label,
                                          boolean active, View.OnClickListener click) {
        LinearLayout b = new LinearLayout(c);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(c, 4), dp(c, 6), dp(c, 4), dp(c, 6));
        b.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        b.setBackground(shape(active ? ACCENT_SOFT : Color.TRANSPARENT, 16, c));
        ImageView iv = iconView(c, iconRes, active ? ACCENT : ICON, 22);
        TextView t = text(c, label, 11, active ? ACCENT : MUTED, active, Gravity.CENTER);
        t.setPadding(0, dp(c, 4), 0, 0);
        b.addView(iv); b.addView(t);
        if (click != null) b.setOnClickListener(click);
        return b;
    }

    /** دکمهٔ عمل افقی با آیکون — منو‌ها و تنظیمات. */
    public static LinearLayout actionButton(Context c, int iconRes, String label,
                                            int bg, int fg, View.OnClickListener click) {
        LinearLayout b = row(c);
        b.setBackground(shape(bg, 14, c));
        b.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 48)));
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(c, 20), dp(c, 20));
        ImageView iv = iconView(c, iconRes, fg, 20);
        iv.setLayoutParams(ip);
        b.addView(iv);
        TextView t = text(c, label, 13, fg, true, Gravity.RIGHT);
        t.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        t.setPadding(dp(c, 10), 0, 0, 0);
        b.addView(t);
        if (click != null) b.setOnClickListener(click);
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
        round(e, CHIP, 16, c);
        e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, SPACE_S);
        e.setLayoutParams(lp);
        return e;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1));
        return v;
    }

    public static TextView section(Context c, String value) {
        TextView t = title(c, value);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(c, SPACE_S);
        t.setLayoutParams(lp);
        return t;
    }

    public static void toast(Context c, String msg) { Toast.makeText(c, msg, Toast.LENGTH_SHORT).show(); }

    public static ScrollView scroll(Context c) {
        ScrollView s = new ScrollView(c);
        s.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        s.setFillViewport(true);
        s.setHorizontalScrollBarEnabled(false);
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
