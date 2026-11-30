package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** نمودار حلقهای پیشرفت روزانه — کاملاً محلی و بر اساس دادههای واقعی. */
public class ProgressRing extends View {
    private int progress = 0;
    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ProgressRing(Context c) {
        super(c);
        bg.setColor(Ui.LINE); bg.setStyle(Paint.Style.STROKE); bg.setStrokeWidth(Ui.dp(c, 12));
        fg.setColor(Ui.ACCENT); fg.setStyle(Paint.Style.STROKE); fg.setStrokeWidth(Ui.dp(c, 12));
        fg.setStrokeCap(Paint.Cap.ROUND);
        txt.setColor(Ui.TEXT); txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(Ui.dp(c, 26)); txt.setTypeface(android.graphics.Typeface.DEFAULT);
    }

    public void setProgress(int p) { progress = Math.max(0, Math.min(100, p)); invalidate(); }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        float pad = Ui.dp(getContext(), 10);
        RectF r = new RectF(pad, pad, w - pad, h - pad);
        c.drawArc(r, 0, 360, false, bg);
        c.drawArc(r, -90, 360f * progress / 100f, false, fg);
        c.drawText(Ui.PersianDateDigits(progress + "%"), w / 2f, h / 2f + Ui.dp(getContext(), 9), txt);
    }
}
