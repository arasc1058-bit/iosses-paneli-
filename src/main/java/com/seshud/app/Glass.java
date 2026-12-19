// Ses Paneli
package com.seshud.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

public class Glass {

    private static final Paint SHADOW = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint TINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint GLASS = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint HI = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint RIM = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF IN = new RectF();
    private static final Path CLIP = new Path();

    public static void body(Canvas c, RectF rc, float r, float d, float a, int tintA,
                            float fill, float fillA, float fr, float hi, boolean shadow) {
        int al = Math.round(255f * a);

        if (shadow) {
            SHADOW.setColor(0xFF000000);
            for (int i = 3; i >= 1; i--) {
                float g = i * d * 1.4f;
                SHADOW.setAlpha(Math.round(20f * a));
                c.drawRoundRect(rc.left - g, rc.top - g + d * 2.5f,
                        rc.right + g, rc.bottom + g + d * 2.5f, r + g, r + g, SHADOW);
            }
        }

        TINT.setColor(0xFF101828);
        TINT.setAlpha(Math.round(tintA * a));
        c.drawRoundRect(rc, r, r, TINT);

        GLASS.setShader(new LinearGradient(rc.left, rc.top, rc.right, rc.bottom,
                new int[]{0x66FFFFFF, 0x26FFFFFF, 0x4DFFFFFF}, null, Shader.TileMode.CLAMP));
        GLASS.setAlpha(al);
        c.drawRoundRect(rc, r, r, GLASS);

        if (fill >= 0f && fillA > 0.01f) {
            CLIP.reset();
            CLIP.addRoundRect(rc, r, r, Path.Direction.CW);
            c.save();
            c.clipPath(CLIP);
            float ft = rc.top + rc.height() * (1f - fill);
            FILL.setShader(new LinearGradient(0f, ft, 0f, rc.bottom,
                    0xF2FFFFFF, 0xD6EEF1FA, Shader.TileMode.CLAMP));
            FILL.setAlpha(Math.round(255f * a * fillA));
            c.drawRoundRect(rc.left, ft, rc.right, rc.bottom + fr, fr, fr, FILL);
            c.restore();
        }

        float in = d * 2.4f;
        float hh = rc.height() * 0.42f;
        IN.set(rc.left + in, rc.top + in, rc.right - in, rc.top + in + hh);
        float ir = Math.max(0f, r - in);
        HI.setShader(new LinearGradient(0f, rc.top, 0f, rc.top + hh,
                0x99FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        HI.setAlpha(Math.round(255f * a * hi));
        c.drawRoundRect(IN, ir, ir, HI);

        RIM.setStyle(Paint.Style.STROKE);
        RIM.setStrokeWidth(1.3f * d);
        float half = RIM.getStrokeWidth() / 2f;
        IN.set(rc.left + half, rc.top + half, rc.right - half, rc.bottom - half);
        RIM.setShader(new LinearGradient(rc.left, rc.top, rc.right, rc.bottom,
                new int[]{0xE6FFFFFF, 0x2EFFFFFF, 0x99FFFFFF}, null, Shader.TileMode.CLAMP));
        RIM.setAlpha(al);
        float rr = Math.max(0f, r - half);
        c.drawRoundRect(IN, rr, rr, RIM);
    }
}
