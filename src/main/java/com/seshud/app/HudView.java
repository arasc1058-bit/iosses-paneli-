// Ses Paneli
package com.seshud.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;

public class HudView extends View {

    public interface Listener {
        void onDragStart();

        void onDrag(float level);

        void onDragEnd();

        void onTap();

        void onOutside();

        void onStream(int index, float level);

        void onStreamEnd();
    }

    private interface FloatSetter {
        void set(float v);
    }

    private static final float PANEL_W = 276f;
    private static final float PANEL_H = 182f;

    private final float d;
    private final RectF rect = new RectF();
    private final RectF tr = new RectF();

    private float open = 0f;
    private float shown = 0f;
    private float panel = 0f;
    private float level = 0.5f;
    private final float[] lv = {0.5f, 0.5f, 0.5f, 0.5f};
    private boolean dragging = false;
    private boolean right = false;
    private boolean simple = false;
    private boolean panelOn = false;
    private int dragIdx = -1;
    private float downY = 0f;
    private long animMs = 700L;
    private PathInterpolator ip = new PathInterpolator(0.32f, 0.72f, 0f, 1f);
    private Listener listener;

    private final ValueAnimator openAnim;
    private final ValueAnimator shownAnim;
    private final ValueAnimator levelAnim;
    private final ValueAnimator panelAnim;

    public HudView(Context ctx) {
        super(ctx);
        d = ctx.getResources().getDisplayMetrics().density;
        openAnim = make(v -> open = v);
        shownAnim = make(v -> shown = v);
        levelAnim = make(v -> level = v);
        panelAnim = make(v -> panel = v);
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void setRight(boolean r) {
        right = r;
        invalidate();
    }

    public void setStyle(int s) {
        simple = s == 3;
        animMs = s == 0 ? 1000L : s == 1 ? 700L : s == 2 ? 320L : 200L;
        ip = s == 0 ? new PathInterpolator(0.22f, 1f, 0.36f, 1f)
                : new PathInterpolator(0.32f, 0.72f, 0f, 1f);
    }

    public void setOpen(boolean o) {
        go(openAnim, open, o ? 1f : 0f, animMs);
    }

    public void setShown(boolean s) {
        go(shownAnim, shown, s ? 1f : 0f, animMs);
    }

    public void setPanel(boolean p) {
        panelOn = p;
        go(panelAnim, panel, p ? 1f : 0f, animMs);
    }

    public void setStreams(float[] v) {
        for (int i = 0; i < 4; i++) lv[i] = clamp(v[i]);
        level = lv[0];
        invalidate();
    }

    public void setLevel(float v, boolean animate) {
        v = clamp(v);
        lv[0] = v;
        if (animate && !dragging) {
            go(levelAnim, level, v, Math.min(animMs, 450L));
        } else {
            levelAnim.cancel();
            level = v;
            invalidate();
        }
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private ValueAnimator make(final FloatSetter s) {
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.addUpdateListener(an -> {
            s.set((float) an.getAnimatedValue());
            invalidate();
        });
        return a;
    }

    private void go(ValueAnimator a, float from, float to, long ms) {
        a.cancel();
        a.setDuration(ms);
        a.setInterpolator(ip);
        a.setFloatValues(from, to);
        a.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (shown <= 0.002f) return;
        float a = simple ? shown : Math.min(1f, shown * 1.5f);

        float wP = d * (7f + 43f * open);
        float hP = d * (140f + 18f * open);
        float tP = d * (36f - 16f * open);
        float w = wP + (d * PANEL_W - wP) * panel;
        float h = hP + (d * PANEL_H - hP) * panel;
        float t = tP + (d * 20f - tP) * panel;
        float m = d * (9f - open);
        float l = right ? getWidth() - m - w : m;
        float rp = wP / 2f;
        float r = Math.min(w / 2f, rp + (d * 38f - rp) * panel);

        c.save();
        if (!simple) {
            float dir = right ? 1f : -1f;
            c.translate(dir * 26f * d * (1f - shown), 0f);
            float sc = 0.9f + 0.1f * shown;
            c.scale(sc, sc, right ? l + w : l, t + h / 2f);
        }

        rect.set(l, t, l + w, t + h);
        int tint = Math.round((77f - 39f * open) * (1f - 0.4f * panel));
        Glass.body(c, rect, r, d, a, tint, level, 1f - panel,
                r * (1f - open), 0.45f + 0.55f * open, true);

        if (open > 0.02f && panel < 0.98f) {
            float ia = open * a * (1f - panel);
            Icons.draw(c, 0, l + w / 2f, t + h - 25f * d,
                    d * 26f * (0.6f + 0.4f * open), Math.round(255f * ia), level);
        }

        if (panel > 0.35f) {
            float p2 = (panel - 0.35f) / 0.65f;
            p2 = p2 * p2;
            for (int i = 0; i < 4; i++) {
                float x = l + d * (16f + 64f * i);
                tr.set(x, t + d * 16f, x + d * 52f, t + d * 166f);
                Glass.body(c, tr, d * 26f, d, a * p2, 100, lv[i], 1f, 0f, 0.25f, false);
                Icons.draw(c, i, tr.centerX(), tr.bottom - d * 24f, d * 26f,
                        Math.round(255f * a * p2), lv[i]);
            }
        }
        c.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_OUTSIDE) {
            if (listener != null) listener.onOutside();
            return true;
        }
        if (panelOn && panel > 0.5f) return panelTouch(e);
        return pillTouch(e);
    }

    private boolean pillTouch(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downY = e.getY();
                dragging = false;
                if (listener != null) listener.onDragStart();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && Math.abs(e.getY() - downY) > 8f * d) dragging = true;
                if (dragging) fromTouch(e.getY());
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    dragging = false;
                    if (listener != null) listener.onDragEnd();
                } else if (listener != null) {
                    listener.onTap();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                if (listener != null) listener.onDragEnd();
                return true;
            default:
                return true;
        }
    }

    private void fromTouch(float y) {
        float top = 20f * d;
        float hh = 158f * d;
        float v = clamp(1f - (y - top) / hh);
        levelAnim.cancel();
        level = v;
        lv[0] = v;
        invalidate();
        if (listener != null) listener.onDrag(v);
    }

    private boolean panelTouch(MotionEvent e) {
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            dragIdx = hit(e.getX(), e.getY());
            if (listener != null) listener.onDragStart();
        }
        if (dragIdx >= 0 && (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE)) {
            streamTo(dragIdx, e.getY());
        }
        if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
            dragIdx = -1;
            if (listener != null) listener.onStreamEnd();
        }
        return true;
    }

    private int hit(float x, float y) {
        float l = right ? getWidth() - 8f * d - PANEL_W * d : 8f * d;
        if (y < 28f * d || y > 194f * d) return -1;
        for (int i = 0; i < 4; i++) {
            float x0 = l + d * (16f + 64f * i);
            if (x >= x0 - 6f * d && x <= x0 + 58f * d) return i;
        }
        return -1;
    }

    private void streamTo(int i, float y) {
        float v = clamp(1f - (y - 36f * d) / (150f * d));
        lv[i] = v;
        if (i == 0) {
            levelAnim.cancel();
            level = v;
        }
        invalidate();
        if (listener != null) listener.onStream(i, v);
    }
}
