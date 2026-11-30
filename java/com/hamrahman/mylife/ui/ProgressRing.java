package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** حلقهٔ پیشرفت حرفهای — طراحی اختصاصی نسخه ۱.۰.۲. */
public class ProgressRing extends View {
    private int progress;
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint num = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cap = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ProgressRing(Context c) {
        super(c);
        float w = Ui.dp(c, 11);
        track.setColor(Ui.LINE); track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(w);
        arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(w);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setShader(new LinearGradient(0, 0, Ui.dp(c, 120), Ui.dp(c, 120),
                Ui.ACCENT, Ui.ACCENT_DARK, Shader.TileMode.CLAMP));
        num.setColor(Ui.TEXT); num.setTextAlign(Paint.Align.CENTER);
        num.setTextSize(Ui.dp(c, 24));
        num.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        cap.setColor(Ui.MUTED); cap.setTextAlign(Paint.Align.CENTER);
        cap.setTextSize(Ui.dp(c, 10));
    }

    public void setProgress(int p) {
        progress = Math.max(0, Math.min(100, p));
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w < 20 || h < 20) return;
        float pad = Ui.dp(getContext(), 10);
        RectF r = new RectF(pad, pad, w - pad, h - pad);
        c.drawArc(r, 0, 360, false, track);
        if (progress > 0) c.drawArc(r, -90, 360f * progress / 100f, false, arc);
        c.drawText(Ui.PersianDateDigits(progress + "%"), w / 2f, h / 2f + Ui.dp(getContext(), 4), num);
        c.drawText("پیشرفت امروز", w / 2f, h / 2f + Ui.dp(getContext(), 20), cap);
    }
}
