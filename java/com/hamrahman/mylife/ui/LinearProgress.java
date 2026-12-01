package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

/** نوار پیشرفت خطی با گرادیان — جایگزین کارت‌های خالی و نمودار‌های مبهم. */
public class LinearProgress extends View {
    private int progress;
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LinearProgress(Context c, int progress, int from, int to) {
        super(c);
        setContentDescription("نوار پیشرفت");
        this.progress = Math.max(0, Math.min(100, progress));
        track.setColor(Ui.LINE);
        fill.setShader(new LinearGradient(0, 0, 100, 0, from, to, Shader.TileMode.CLAMP));
    }

    public void setProgress(int p) {
        progress = Math.max(0, Math.min(100, p));
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        int h = getHeight(), w = getWidth();
        if (w <= 0 || h <= 0) return;
        float r = h / 2f;
        c.drawRoundRect(0, 0, w, h, r, r, track);
        float end = w * progress / 100f;
        if (end > 1) c.drawRoundRect(0, 0, end, h, r, r, fill);
    }
}
