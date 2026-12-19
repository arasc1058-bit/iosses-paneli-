// Ses Paneli
package com.seshud.app;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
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

    private static final int THIN_TRACK = 0x8C121028;
    private static final int PILL_TRACK = 0xC7D6D6E2;
    private static final int FILL = 0xFFF2F2F7;
    private static final int ICON = 0xFF6B6B7E;

    private final float d;
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint waveP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clip = new Path();
    private final Path speaker = new Path();
    private final Path[] waves = new Path[3];
    private final ArgbEvaluator argb = new ArgbEvaluator();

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
    private static int mul(int color, float f) {
        int al = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, f)));
        return (al << 24) | (color & 0x00FFFFFF);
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
        rect.set(l, t, l + w, t + h);

        int tc = (Integer) argb.evaluate(open, THIN_TRACK, PILL_TRACK);
        track.setColor(mul(tc, a));
        c.drawRoundRect(rect, r, r, track);

        clip.reset();
        clip.addRoundRect(rect, r, r, Path.Direction.CW);
        c.save();
        c.clipPath(clip);
        float ft = t + h * (1f - level);
        float rr = r * (1f - open);
        fillP.setColor(mul(FILL, a));
        c.drawRoundRect(l, ft, l + w, t + h + rr, rr, rr, fillP);
        c.restore();

        if (open > 0.02f) {
            float ia = open * a;
            float k = 0.6f + 0.4f * open;
            float cx = l + w / 2f;
            float cy = t + h - 25f * d;
            c.save();
            c.translate(cx - 13f * d * k, cy - 13f * d * k);
            c.scale(d * k, d * k);
            iconP.setColor(mul(ICON, ia));
            c.drawPath(speaker, iconP);
            float[] th = {0f, 0.33f, 0.66f};
            for (int i = 0; i < 3; i++) {
                float vis = level > th[i] ? 1f : 0f;
                waveP.setColor(mul(ICON, ia * vis));
                c.drawPath(waves[i], waveP);
            }
            c.restore();
        }
        c.restore();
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
