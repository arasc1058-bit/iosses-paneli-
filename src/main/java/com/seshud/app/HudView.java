// Ses Paneli
package com.seshud.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;

public class HudView extends View {

    public interface Listener {
        void onDragStart();

        void onDrag(float level);

        void onDragEnd();
    }

    private interface FloatSetter {
        void set(float v);
    }

    private static final int ICON = 0xFF3F6DF5;

    private final float d;
    private final Paint shadowP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tintP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glassP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hiP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint waveP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final RectF inner = new RectF();
    private final Path clip = new Path();
    private final Path speaker = new Path();
    private final Path[] waves = new Path[3];

    private float open = 0f;
    private float shown = 0f;
    private float level = 0.5f;
    private boolean dragging = false;
    private Listener listener;

    private final ValueAnimator openAnim;
    private final ValueAnimator shownAnim;
    private final ValueAnimator levelAnim;
    public HudView(Context ctx) {
        super(ctx);
        d = ctx.getResources().getDisplayMetrics().density;

        iconP.setStyle(Paint.Style.FILL);
        waveP.setStyle(Paint.Style.STROKE);
        waveP.setStrokeWidth(2f);
        waveP.setStrokeCap(Paint.Cap.ROUND);
        rimP.setStyle(Paint.Style.STROKE);
        rimP.setStrokeWidth(1.3f * d);

        speaker.moveTo(3f, 9.5f);
        speaker.lineTo(7f, 9.5f);
        speaker.lineTo(13f, 4.5f);
        speaker.lineTo(13f, 21.5f);
        speaker.lineTo(7f, 16.5f);
        speaker.lineTo(3f, 16.5f);
        speaker.close();

        for (int i = 0; i < 3; i++) waves[i] = new Path();
        waves[0].moveTo(16.5f, 10f);
        waves[0].quadTo(18.79f, 13f, 16.5f, 16f);
        waves[1].moveTo(19f, 7.5f);
        waves[1].quadTo(23.38f, 13f, 19f, 18.5f);
        waves[2].moveTo(21.5f, 5f);
        waves[2].quadTo(27.98f, 13f, 21.5f, 21f);

        openAnim = make(700, v -> open = v);
        shownAnim = make(700, v -> shown = v);
        levelAnim = make(450, v -> level = v);
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void setOpen(boolean o) {
        go(openAnim, open, o ? 1f : 0f);
    }

    public void setShown(boolean s) {
        go(shownAnim, shown, s ? 1f : 0f);
    }

    public void setLevel(float v, boolean animate) {
        v = Math.max(0f, Math.min(1f, v));
        if (animate && !dragging) {
            go(levelAnim, level, v);
        } else {
            levelAnim.cancel();
            level = v;
            invalidate();
        }
    }
    private ValueAnimator make(long ms, final FloatSetter s) {
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(ms);
        a.setInterpolator(new PathInterpolator(0.32f, 0.72f, 0f, 1f));
        a.addUpdateListener(an -> {
            s.set((float) an.getAnimatedValue());
            invalidate();
        });
        return a;
    }

    private void go(ValueAnimator a, float from, float to) {
        a.cancel();
        a.setFloatValues(from, to);
        a.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (shown <= 0.002f) return;
        float a = Math.min(1f, shown * 1.5f);

        float w = d * (7f + 43f * open);
        float h = d * (140f + 18f * open);
        float l = d * (9f - open);
        float t = d * (36f - 16f * open);
        float r = w / 2f;

        c.save();
        c.translate(-26f * d * (1f - shown), 0f);
        float sc = 0.9f + 0.1f * shown;
        c.scale(sc, sc, l, t + h / 2f);

        drawBody(c, l, t, w, h, r, a);
        if (open > 0.02f) drawIcon(c, l, t, w, h, a);

        c.restore();
    }
    private void drawBody(Canvas c, float l, float t, float w, float h, float r, float a) {
        int al = Math.round(255f * a);
        rect.set(l, t, l + w, t + h);

        for (int i = 3; i >= 1; i--) {
            float g = i * d * 1.4f;
            shadowP.setColor(0);
            shadowP.setAlpha(Math.round(20f * a));
            c.drawRoundRect(l - g, t - g + d * 2.5f, l + w + g, t + h + g + d * 2.5f,
                    r + g, r + g, shadowP);
        }

        tintP.setColor(0xFF101828);
        tintP.setAlpha(Math.round((77f - 39f * open) * a));
        c.drawRoundRect(rect, r, r, tintP);

        glassP.setShader(new LinearGradient(l, t, l + w, t + h,
                new int[]{0x66FFFFFF, 0x26FFFFFF, 0x4DFFFFFF}, null, Shader.TileMode.CLAMP));
        glassP.setAlpha(al);
        c.drawRoundRect(rect, r, r, glassP);

        clip.reset();
        clip.addRoundRect(rect, r, r, Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        float ft = t + h * (1f - level);
        float rr = r * (1f - open);
        fillP.setShader(new LinearGradient(0f, ft, 0f, t + h,
                0xF2FFFFFF, 0xD6EEF1FA, Shader.TileMode.CLAMP));
        fillP.setAlpha(al);
        c.drawRoundRect(l, ft, l + w, t + h + rr, rr, rr, fillP);
        c.restore();

        float in = d * 2.4f;
        float hh = h * 0.42f;
        inner.set(l + in, t + in, l + w - in, t + in + hh);
        float ir = Math.max(0f, r - in);
        hiP.setShader(new LinearGradient(0f, t, 0f, t + hh,
                0x99FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        hiP.setAlpha(Math.round(255f * a * (0.45f + 0.55f * open)));
        c.drawRoundRect(inner, ir, ir, hiP);

        float half = rimP.getStrokeWidth() / 2f;
        inner.set(l + half, t + half, l + w - half, t + h - half);
        rimP.setShader(new LinearGradient(l, t, l + w, t + h,
                new int[]{0xE6FFFFFF, 0x2EFFFFFF, 0x99FFFFFF}, null, Shader.TileMode.CLAMP));
        rimP.setAlpha(al);
        float rr2 = Math.max(0f, r - half);
        c.drawRoundRect(inner, rr2, rr2, rimP);
    }

    private void drawIcon(Canvas c, float l, float t, float w, float h, float a) {
        float ia = open * a;
        float k = 0.6f + 0.4f * open;
        float cx = l + w / 2f;
        float cy = t + h - 25f * d;
        c.save();
        c.translate(cx - 13f * d * k, cy - 13f * d * k);
        c.scale(d * k, d * k);
        iconP.setColor(ICON);
        iconP.setAlpha(Math.round(255f * ia));
        c.drawPath(speaker, iconP);
        float[] th = {0f, 0.33f, 0.66f};
        for (int i = 0; i < 3; i++) {
            float vis = level > th[i] ? 1f : 0f;
            waveP.setColor(ICON);
            waveP.setAlpha(Math.round(255f * ia * vis));
            c.drawPath(waves[i], waveP);
        }
        c.restore();
    }
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                if (listener != null) listener.onDragStart();
                fromTouch(e.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) fromTouch(e.getY());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    if (listener != null) listener.onDragEnd();
                }
                return true;
            default:
                return true;
        }
    }

    private void fromTouch(float y) {
        float top = 20f * d;
        float hh = 158f * d;
        float v = 1f - (y - top) / hh;
        v = Math.max(0f, Math.min(1f, v));
        levelAnim.cancel();
        level = v;
        invalidate();
        if (listener != null) listener.onDrag(v);
    }
}
