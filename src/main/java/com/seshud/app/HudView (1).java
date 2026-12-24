// Ses Paneli
package com.seshud.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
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

        void onMute();

        void onMode(int mode);
    }

    private interface FloatSetter {
        void set(float v);
    }

    public static final float PANEL_W = 276f;
    public static final float PANEL_H = 280f;
    private static final String[] MODE_NAMES = {"Ses", "Titreşim", "Sessiz"};

    private final float base;
    private float d;
    private final RectF rect = new RectF();
    private final RectF tr = new RectF();
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float open = 0f;
    private float shown = 0f;
    private float panel = 0f;
    private float level = 0.5f;
    private float shift = 0f;
    private final float[] lv = {0.5f, 0.5f, 0.5f, 0.5f, 0.5f};
    private int mode = 0;
    private boolean dragging = false;
    private boolean right = false;
    private boolean land = false;
    private boolean simple = false;
    private boolean heavy = false;
    private boolean showNum = false;
    private boolean longMode = false;
    private boolean island = false;
    private int pressPct = 0;
    private int waveAmpPct = 0;
    private int openSpd = 100;
    private int closeSpd = 100;
    private float pulseK = 0f;
    private float waveK = 0f;
    private boolean longFired = false;
    private boolean muteHit = false;
    private boolean panelOn = false;
    private int themeBar = 0;
    private int themeMix = 0;
    private int dragKind = 0;
    private int dragIdx = -1;
    private float downX = 0f;
    private float downY = 0f;
    private long animMs = 700L;
    private PathInterpolator ip = new PathInterpolator(0.32f, 0.72f, 0f, 1f);
    private Listener listener;

    private final ValueAnimator openAnim;
    private final ValueAnimator shownAnim;
    private final ValueAnimator levelAnim;
    private final ValueAnimator panelAnim;
    private final ValueAnimator pulseAnim;
    private final ValueAnimator waveAnim;

    private final Runnable longRun = new Runnable() {
        @Override
        public void run() {
            if (!dragging && !muteHit) {
                longFired = true;
                if (listener != null) listener.onTap();
            }
        }
    };

    public HudView(Context ctx) {
        super(ctx);
        base = ctx.getResources().getDisplayMetrics().density;
        d = base;
        txt.setTextAlign(Paint.Align.CENTER);
        openAnim = make(v -> open = v);
        shownAnim = make(v -> shown = v);
        levelAnim = make(v -> level = v);
        panelAnim = make(v -> panel = v);
        pulseAnim = make(v -> pulseK = v);
        waveAnim = make(v -> waveK = v);
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void configure(Prefs p, boolean landscape) {
        land = landscape;
        island = p.island();
        right = p.side() == Prefs.RIGHT;
        d = base * p.scale();
        themeBar = p.themeBar();
        themeMix = p.themeMix();
        heavy = p.intensity() == 1;
        showNum = p.showNum();
        longMode = p.longPress();
        pressPct = p.press();
        waveAmpPct = p.wave();
        openSpd = Math.max(25, p.openSpd());
        closeSpd = Math.max(25, p.closeSpd());
        int[] icons = {0xFF3F6DF5, 0xFF6B6B7E, 0xFFFFFFFF, 0xFF1C1C1E};
        Icons.color = icons[Math.max(0, Math.min(icons.length - 1, p.iconColor()))];
        Glass.configure(p);
        int s = p.anim();
        simple = s == 3;
        animMs = s == 0 ? 1000L : s == 1 ? 700L : s == 2 ? 320L : s == 3 ? 200L : 650L;
        ip = s == 0 ? new PathInterpolator(0.22f, 1f, 0.36f, 1f)
                : s == 4 ? new PathInterpolator(0.34f, 1.56f, 0.64f, 1f)
                : new PathInterpolator(0.32f, 0.72f, 0f, 1f);
        invalidate();
    }

    public void setShift(float px) {
        shift = px;
    }

    public void setMode(int m) {
        mode = m;
        invalidate();
    }

    public void setOpen(boolean o) {
        go(openAnim, open, o ? 1f : 0f, dur(o));
    }

    public void setShown(boolean s) {
        go(shownAnim, shown, s ? 1f : 0f, dur(s));
    }

    public void setPanel(boolean p) {
        panelOn = p;
        go(panelAnim, panel, p ? 1f : 0f, dur(p));
    }

    public void setStreams(float[] v) {
        for (int i = 0; i < 5; i++) lv[i] = clamp(v[i]);
        level = lv[0];
        invalidate();
    }

    public void setLevel(float v, boolean animate) {
        v = clamp(v);
        lv[0] = v;
        if (animate && !dragging) {
            go(levelAnim, level, v, Math.min(animMs, 450L));
            kickWave();
        } else {
            levelAnim.cancel();
            level = v;
            invalidate();
        }
    }

    private long dur(boolean opening) {
        return Math.max(60L, animMs * 100L / (opening ? openSpd : closeSpd));
    }

    public void pulse() {
        if (pressPct > 0) go(pulseAnim, 1f, 0f, 300L);
    }

    private void kickWave() {
        if (waveAmpPct > 0) go(waveAnim, 1f, 0f, 1100L);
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
        float op = land ? 1f : open;

        float wP;
        float hP;
        float tP;
        float m;
        float rp;
        if (land) {
            wP = d * 210f;
            hP = d * 48f;
            tP = d * 12f;
            m = d * 8f;
            rp = hP / 2f;
        } else {
            wP = d * (7f + 43f * open);
            hP = d * (140f + 18f * open);
            tP = d * (36f - 16f * open);
            m = d * (9f - open);
            rp = wP / 2f;
        }
        float w = wP + (d * PANEL_W - wP) * panel;
        float h = hP + (d * PANEL_H - hP) * panel;
        float t = tP + (d * 20f - tP) * panel;
        boolean rt = right && !land;
        float l = rt ? getWidth() - m - w : m;
        float r = Math.min(Math.min(w, h) / 2f, rp + (d * 38f - rp) * panel);

        c.save();
        c.translate(0f, shift * (1f - panel));
        float sc = (simple ? 1f : 0.9f + 0.1f * shown)
                * (1f - 0.08f * (pressPct / 100f) * pulseK);
        if (!simple) {
            if (land) {
                c.translate(0f, -26f * d * (1f - shown));
            } else {
                c.translate((rt ? 1f : -1f) * 26f * d * (1f - shown), 0f);
            }
        }
        if (sc != 1f) {
            if (land) {
                c.scale(sc, sc, l + w / 2f, t);
            } else {
                c.scale(sc, sc, rt ? l + w : l, t + h / 2f);
            }
        }

        Glass.theme = panel > 0.5f ? themeMix : (island ? 3 : themeBar);
        Glass.heavy = heavy;
        rect.set(l, t, l + w, t + h);
        int tint = Math.round((77f - 39f * op) * (1f - 0.4f * panel));
        float fr = land ? d * 8f : r * (1f - open);
        Glass.glow(c, rect, r, d, a);
        Glass.waveAmp = d * 5f * (waveAmpPct / 100f) * waveK * (1f - panel);
        Glass.wavePhase = (1f - waveK) * 14f;
        Glass.body(c, rect, r, d, a, tint, level, 1f - panel, fr,
                0.45f + 0.55f * op, true, land);
        Glass.waveAmp = 0f;

        if (panel < 0.98f) drawPillContent(c, l, t, w, h, a, op);
        if (land && panel < 0.98f) drawMute(c, l, w, tP, a);
        if (panel > 0.35f) drawPanel(c, l, t, a);
        c.restore();
    }

    private void drawPillContent(Canvas c, float l, float t, float w, float h, float a, float op) {
        float ia = op * a * (1f - panel);
        if (ia <= 0.01f) return;
        int al = Math.round(255f * ia);
        int kind = level <= 0.001f ? 4 : 0;
        if (land) {
            Icons.draw(c, kind, l + 28f * d, t + h / 2f, d * 24f, al, level);
        } else if (op > 0.02f) {
            Icons.draw(c, kind, l + w / 2f, t + h - 25f * d,
                    d * 26f * (0.6f + 0.4f * op), al, level);
        }
        if (showNum && op > 0.6f) {
            String s = String.valueOf(Math.round(level * 100f));
            float ta = (op - 0.6f) / 0.4f * a * (1f - panel);
            if (land) {
                float nx = l + w - 34f * d;
                boolean onFill = l + w * level > nx - 14f * d;
                number(c, s, nx, t + h / 2f + 7f * d, 19f,
                        onFill ? 0xFF1C1C1E : 0xFFFFFFFF, ta);
            } else {
                float ty = t + 40f * d;
                boolean onFill = t + h * (1f - level) < ty - 14f * d;
                number(c, s, l + w / 2f, ty, 22f, onFill ? 0xFF1C1C1E : 0xFFFFFFFF, ta);
            }
        }
    }

    private void drawMute(Canvas c, float l, float w, float tP, float a) {
        float ba = a * (1f - panel);
        float bx = l + w + 10f * d;
        tr.set(bx, tP, bx + 48f * d, tP + 48f * d);
        Glass.body(c, tr, 24f * d, d, ba, 40, -1f, 0f, 0f, 0.35f, true, false);
        Icons.draw(c, 4, tr.centerX(), tr.centerY(), 22f * d, Math.round(255f * ba), 0f);
    }

    private void drawPanel(Canvas c, float l, float t, float a) {
        float p2 = (panel - 0.35f) / 0.65f;
        p2 = p2 * p2;
        float pa = a * p2;
        int al = Math.round(255f * pa);

        for (int i = 0; i < 4; i++) {
            float x = l + d * (16f + 64f * i);
            tr.set(x, t + d * 16f, x + d * 52f, t + d * 166f);
            Glass.body(c, tr, d * 26f, d, pa, 100, lv[i], 1f, 0f, 0.25f, false, false);
            int kind = i == 0 && lv[0] <= 0.001f ? 4 : i;
            Icons.draw(c, kind, tr.centerX(), tr.bottom - d * 24f, d * 26f, al, lv[i]);
        }

        Icons.draw(c, 7, l + 28f * d, t + 193f * d, d * 22f, al, 0f, 0xFFFFFFFF);
        text(c, "Sistem", l + 56f * d, t + 181f * d, 11f, Paint.Align.LEFT,
                0xFFFFFFFF, Math.round(210f * pa));
        tr.set(l + 56f * d, t + 186f * d, l + 260f * d, t + 200f * d);
        Glass.body(c, tr, 7f * d, d, pa, 100, lv[4], 1f, 7f * d, 0.2f, false, true);

        float cw = d * 244f / 3f;
        for (int i = 0; i < 3; i++) {
            float cx = l + d * 16f + cw * (i + 0.5f);
            float cy = t + d * 232f;
            boolean sel = mode == i;
            if (sel) {
                cp.setColor(0xFFFFFFFF);
                cp.setAlpha(al);
                c.drawCircle(cx, cy, 17f * d, cp);
            }
            int kind = i == 0 ? 1 : i == 1 ? 5 : 6;
            Icons.draw(c, kind, cx, cy, d * 22f, al, 0f, sel ? Icons.color : 0xFFFFFFFF);
            text(c, MODE_NAMES[i], cx, t + 266f * d, 11f, Paint.Align.CENTER,
                    0xFFFFFFFF, Math.round(220f * pa));
        }
    }

    private void number(Canvas c, String s, float x, float y, float size, int color, float alpha) {
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(d * size);
        txt.setFakeBoldText(true);
        txt.setColor(color);
        txt.setAlpha(Math.round(255f * clamp(alpha)));
        c.drawText(s, x, y, txt);
    }

    private void text(Canvas c, String s, float x, float y, float size, Paint.Align al,
                      int color, int alpha) {
        txt.setTextAlign(al);
        txt.setTextSize(d * size);
        txt.setFakeBoldText(false);
        txt.setColor(color);
        txt.setAlpha(alpha);
        c.drawText(s, x, y, txt);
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
        float x = e.getX();
        float y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = x;
                downY = y;
                dragging = false;
                longFired = false;
                muteHit = land && inMute(x, y);
                if (listener != null) listener.onDragStart();
                if (longMode && !muteHit) postDelayed(longRun, 450L);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!dragging && !muteHit && !longFired) {
                    float dist = land ? Math.abs(x - downX) : Math.abs(y - downY);
                    if (dist > 8f * d) {
                        dragging = true;
                        removeCallbacks(longRun);
                    }
                }
                if (dragging) fromTouch(land ? x : y);
                return true;
            case MotionEvent.ACTION_UP:
                removeCallbacks(longRun);
                if (muteHit) {
                    muteHit = false;
                    if (listener != null) listener.onMute();
                } else if (dragging) {
                    dragging = false;
                    if (listener != null) listener.onDragEnd();
                } else if (longFired) {
                    longFired = false;
                } else if (listener != null) {
                    if (longMode) listener.onDragEnd();
                    else listener.onTap();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                removeCallbacks(longRun);
                dragging = false;
                muteHit = false;
                if (listener != null) listener.onDragEnd();
                return true;
            default:
                return true;
        }
    }

    private boolean inMute(float x, float y) {
        float bx = d * 228f;
        float by = d * 12f;
        return x >= bx - 6f * d && x <= bx + 54f * d && y >= by - 6f * d && y <= by + 54f * d;
    }

    private void fromTouch(float p) {
        float v = land ? (p - 8f * d) / (210f * d) : 1f - (p - 20f * d) / (158f * d);
        v = clamp(v);
        levelAnim.cancel();
        level = v;
        lv[0] = v;
        invalidate();
        if (listener != null) listener.onDrag(v);
    }

    private float panelLeft() {
        return right && !land ? getWidth() - 8f * d - PANEL_W * d : 8f * d;
    }

    private boolean panelTouch(MotionEvent e) {
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            if (listener != null) listener.onDragStart();
            panelDown(e.getX(), e.getY());
        }
        if (dragKind != 0 && act == MotionEvent.ACTION_MOVE) panelDrag(e.getX(), e.getY());
        if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
            dragKind = 0;
            dragIdx = -1;
            if (listener != null) listener.onStreamEnd();
        }
        return true;
    }

    private void panelDown(float x, float y) {
        dragKind = 0;
        dragIdx = -1;
        float u = (x - panelLeft()) / d;
        float v = (y - 20f * d) / d;
        if (v >= 8f && v <= 174f) {
            for (int i = 0; i < 4; i++) {
                float x0 = 16f + 64f * i;
                if (u >= x0 - 6f && u <= x0 + 58f) {
                    dragKind = 1;
                    dragIdx = i;
                }
            }
        } else if (v > 174f && v <= 208f) {
            if (u >= 48f && u <= 268f) dragKind = 2;
        } else if (v > 208f && v <= 274f) {
            if (u >= 16f && u <= 260f) {
                int i = Math.min(2, (int) ((u - 16f) / (244f / 3f)));
                mode = i;
                invalidate();
                if (listener != null) listener.onMode(i);
            }
        }
        if (dragKind != 0) panelDrag(x, y);
    }

    private void panelDrag(float x, float y) {
        if (dragKind == 1) {
            float v = clamp(1f - (y - 36f * d) / (150f * d));
            int i = dragIdx;
            lv[i] = v;
            if (i == 0) {
                levelAnim.cancel();
                level = v;
            }
            invalidate();
            if (listener != null) listener.onStream(i, v);
        } else if (dragKind == 2) {
            float v = clamp((x - panelLeft() - 56f * d) / (204f * d));
            lv[4] = v;
            invalidate();
            if (listener != null) listener.onStream(4, v);
        }
    }
}
