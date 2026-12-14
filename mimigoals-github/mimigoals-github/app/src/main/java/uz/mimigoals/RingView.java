package uz.mimigoals;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Doiraviy progress: o'rtada katta matn va ostida kichik izoh. */
public class RingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private float fraction;
    private String bigText = "";
    private String smallText = "";

    public RingView(Context c) {
        this(c, null);
    }

    public RingView(Context c, AttributeSet a) {
        super(c, a);
        float d = getResources().getDisplayMetrics().density;
        track.setStyle(Paint.Style.STROKE);
        track.setColor(0xFFEADFFB);
        arc.setStyle(Paint.Style.STROKE);
        arc.setColor(0xFF7C3AED);
        arc.setStrokeCap(Paint.Cap.ROUND);
        big.setColor(0xFF2D1B4E);
        big.setFakeBoldText(true);
        big.setTextAlign(Paint.Align.CENTER);
        small.setColor(0xFF8B7BA8);
        small.setTextAlign(Paint.Align.CENTER);
        small.setTextSize(13 * d);
    }

    void set(float fraction, String bigText, String smallText) {
        this.fraction = Math.max(0f, Math.min(1f, fraction));
        this.bigText = bigText;
        this.smallText = smallText == null ? "" : smallText;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h);
        float stroke = size * 0.09f;
        track.setStrokeWidth(stroke);
        arc.setStrokeWidth(stroke);
        float pad = stroke / 2f + 2;
        box.set((w - size) / 2f + pad, (h - size) / 2f + pad, (w + size) / 2f - pad, (h + size) / 2f - pad);
        canvas.drawArc(box, 0, 360, false, track);
        if (fraction > 0f) {
            canvas.drawArc(box, -90, 360f * fraction, false, arc);
        }
        big.setTextSize(size * (bigText.length() > 4 ? 0.2f : 0.26f));
        float cy = h / 2f;
        canvas.drawText(bigText, w / 2f, cy + (smallText.length() > 0 ? 0 : big.getTextSize() * 0.35f), big);
        if (smallText.length() > 0) {
            canvas.drawText(smallText, w / 2f, cy + big.getTextSize() * 0.75f, small);
        }
    }
}
