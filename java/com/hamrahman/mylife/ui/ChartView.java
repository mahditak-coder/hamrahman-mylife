package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.util.List;

/** نمودار ستونی ساده و واقعی بر اساس داده‌های ثبت‌شده. */
public class ChartView extends View {
    private final List<Integer> values;
    private final List<String> labels;
    private final int color;
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ChartView(Context c, List<Integer> values, List<String> labels, int color) {
        super(c);
        this.values = values; this.labels = labels; this.color = color;
        bar.setColor(color);
        line.setColor(Ui.LINE); line.setStrokeWidth(Ui.dp(c, 1));
        label.setColor(Ui.MUTED); label.setTextSize(Ui.dp(c, 11));
        label.setTypeface(Ui.font(c, false));
        label.setTextAlign(Paint.Align.CENTER);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (values == null || values.isEmpty() || w < 20 || h < 20) return;
        float bottom = h - Ui.dp(getContext(), 24);
        canvas.drawLine(0, bottom, w, bottom, line);
        int max = 1;
        for (int v : values) if (v > max) max = v;
        float slot = (float) w / values.size();
        float bw = Math.min(slot * 0.62f, Ui.dp(getContext(), 30));
        for (int i = 0; i < values.size(); i++) {
            float x = i * slot + (slot - bw) / 2f;
            float bh = (float) values.get(i) / max * (bottom - Ui.dp(getContext(), 20));
            canvas.drawRect(x, bottom - bh, x + bw, bottom, bar);
            if (i < labels.size()) {
                canvas.drawText(Ui.PersianDateDigits(labels.get(i)), i * slot + slot / 2f, h - Ui.dp(getContext(), 6), label);
            }
        }
    }
}
