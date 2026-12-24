// Ses Paneli
package com.seshud.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

public class PreviewView extends View {

    private final Prefs prefs;
    private final float d;
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wall = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF phone = new RectF();
    private final RectF bar = new RectF();
    private boolean land = false;
    private Runnable onChange;

    public PreviewView(Context c, Prefs prefs) {
        super(c);
        this.prefs = prefs;
        d = c.getResources().getDisplayMetrics().density;
    }

    public void setLandscape(boolean l) {
        land = l;
        requestLayout();
        invalidate();
    }

    public void setOnChange(Runnable r) {
        onChange = r;
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(View.MeasureSpec.getSize(w), Math.round(d * (land ? 200f : 350f)));
    }

    private float barW() {
        return (land || prefs.island() ? 92f : 20f) * d * prefs.scale();
    }

    private float barH() {
        return (land || prefs.island() ? 22f : 63f) * d * prefs.scale();
    }

    private void layoutPhone() {
        float pw = d * (land ? 330f : 165f);
        float ph = d * (land ? 165f : 330f);
        float x = (getWidth() - pw) / 2f;
        float y = d * 10f;
        phone.set(x, y, x + pw, y + ph);
    }

    @Override
    protected void onDraw(Canvas c) {
        layoutPhone();
        body.setColor(0xFF1B1D29);
        c.drawRoundRect(phone, 24f * d, 24f * d, body);
        wall.setShader(new LinearGradient(phone.left, phone.top, phone.right, phone.bottom,
                new int[]{0xFF1E2A78, 0xFF2AA9E8, 0xFF3F3FA8, 0xFF0F1230}, null,
                Shader.TileMode.CLAMP));
        c.drawRoundRect(phone.left + 5f * d, phone.top + 5f * d, phone.right - 5f * d,
                phone.bottom - 5f * d, 20f * d, 20f * d, wall);

        float bw = barW();
        float bh = barH();
        Glass.configure(prefs);
        Glass.theme = prefs.island() ? 3 : prefs.themeBar();
        boolean horizontal = land || prefs.island();
        if (horizontal) {
            float total = bw + bh + 4f * d;
            float f = land ? prefs.hpct() / 100f : 0.5f;
            float x = phone.left + 10f * d + (phone.width() - 20f * d - total) * f;
            float y = phone.top + 12f * d;
            bar.set(x, y, x + bw, y + bh);
            Glass.body(c, bar, bh / 2f, d, 1f, 50, 0.6f, 1f, 4f * d, 0.5f, true, true);
            bar.set(x + bw + 4f * d, y, x + bw + 4f * d + bh, y + bh);
            Glass.body(c, bar, bh / 2f, d, 1f, 40, -1f, 0f, 0f, 0.4f, true, false);
        } else {
            float x = prefs.side() == Prefs.LEFT ? phone.left + 10f * d
                    : phone.right - 10f * d - bw;
            float y = phone.top + 14f * d + (phone.height() - 28f * d - bh) * prefs.vpct() / 100f;
            bar.set(x, y, x + bw, y + bh);
            Glass.body(c, bar, bw / 2f, d, 1f, 50, 0.6f, 1f, 0f, 0.5f, true, false);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int act = e.getActionMasked();
        if (!land && prefs.island()) return true;
        if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_MOVE) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            layoutPhone();
            if (land) {
                float total = barW() + barH() + 4f * d;
                float room = phone.width() - 20f * d - total;
                float f = (e.getX() - phone.left - 10f * d - total / 2f) / room;
                prefs.set("hpct", Math.round(Math.max(0f, Math.min(1f, f)) * 100f));
            } else {
                prefs.set("side", e.getX() < phone.centerX() ? Prefs.LEFT : Prefs.RIGHT);
                float room = phone.height() - 28f * d - barH();
                float f = (e.getY() - phone.top - 14f * d - barH() / 2f) / room;
                prefs.set("vpct", Math.round(Math.max(0f, Math.min(1f, f)) * 100f));
            }
            invalidate();
            if (onChange != null) onChange.run();
        }
        return true;
    }
}
