package uz.mimigoals;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Oddiy ustunli grafik. */
public class BarChartView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint value = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float[] values = new float[0];
    private String[] labels = new String[0];

    public BarChartView(Context c) {
        this(c, null);
    }

    public BarChartView(Context c, AttributeSet a) {
        super(c, a);
        float d = getResources().getDisplayMetrics().density;
        label.setColor(0xFF8B7BA8);
        label.setTextAlign(Paint.Align.CENTER);
        label.setTextSize(11 * d);
        value.setColor(0xFF6D28D9);
        value.setTextAlign(Paint.Align.CENTER);
        value.setTextSize(11 * d);
        value.setFakeBoldText(true);
    }

    void set(float[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = values.length;
        if (n == 0) {
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        float w = getWidth();
        float h = getHeight();
        float labelH = 18 * d;
        float top = 16 * d;
        float chartH = h - labelH - top;
        float max = 1f;
        for (float v : values) {
            max = Math.max(max, v);
        }
        float slot = w / n;
        float barW = Math.min(slot * 0.55f, 28 * d);
        for (int i = 0; i < n; i++) {
            float cx = slot * i + slot / 2f;
            float bh = Math.max(4 * d, chartH * values[i] / max);
            bar.setColor(values[i] == max && max > 0 ? 0xFF7C3AED : 0xFFC4B5FD);
            rect.set(cx - barW / 2f, top + chartH - bh, cx + barW / 2f, top + chartH);
            canvas.drawRoundRect(rect, 8 * d, 8 * d, bar);
            if (values[i] > 0) {
                canvas.drawText(String.valueOf((int) values[i]), cx, top + chartH - bh - 4 * d, value);
            }
            canvas.drawText(labels[i], cx, h - 4 * d, label);
        }
    }
}
