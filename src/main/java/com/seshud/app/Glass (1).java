// Ses Paneli
package com.seshud.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

public class Glass {

    public static int theme = 0;
    public static boolean heavy = false;
    public static boolean eco = false;
    public static int tint = 0;
    public static int fillTop = 0xF2FFFFFF;
    public static int fillBot = 0xD6EEF1FA;
    public static boolean glow = false;
    public static int glowColor = 0xFF3F6DF5;
    public static int glowPower = 60;
    public static float waveAmp = 0f;
    public static float wavePhase = 0f;

    private static final int[] TINTS = {0, 0xFF1E4FD8, 0xFF6B3FD8, 0xFF1FA45A,
            0xFFD83A3A, 0xFFE8892A, 0xFFD8499B, 0xFFEDEDF5};
    private static final int[] FILLS = {0, 0xFF4C8DFF, 0xFF34C759, 0xFFFF9F0A,
            0xFFFF5C9A, 0xFFA78BFA};
    private static final int[] GLOWS = {0xFF3F6DF5, 0xFF8B5CF6, 0xFF34C759,
            0xFFFF4DA6, 0xFFFFFFFF};

    private static final Paint SHADOW = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint TINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint GLASS = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint HI = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint RIM = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint GLOW = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF IN = new RectF();
    private static final Path CLIP = new Path();
    private static final Path WAVE = new Path();

    private static int idx(int v, int n) {
        return Math.max(0, Math.min(n - 1, v));
    }

    private static int darken(int c) {
        int r = Math.round(((c >> 16) & 0xFF) * 0.82f);
        int g = Math.round(((c >> 8) & 0xFF) * 0.82f);
        int b = Math.round((c & 0xFF) * 0.82f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static void configure(Prefs p) {
        heavy = p.intensity() == 1;
        eco = p.eco();
        tint = TINTS[idx(p.tint(), TINTS.length)];
        int f = FILLS[idx(p.fillColor(), FILLS.length)];
        if (f == 0) {
            fillTop = 0xF2FFFFFF;
            fillBot = 0xD6EEF1FA;
        } else {
            fillTop = f;
            fillBot = darken(f);
        }
        glow = p.glow();
        glowColor = GLOWS[idx(p.glowColor(), GLOWS.length)];
        glowPower = p.glowPower();
    }

    public static void glow(Canvas c, RectF rc, float r, float d, float a) {
        if (!glow || glowPower <= 0) return;
        GLOW.setStyle(Paint.Style.STROKE);
        GLOW.setStrokeWidth(d * 3f);
        GLOW.setColor(glowColor);
        for (int i = 6; i >= 1; i--) {
            float g = i * d * 1.5f;
            float k = 0.34f - i * 0.045f;
            GLOW.setAlpha(Math.round(255f * a * (glowPower / 100f) * k));
            c.drawRoundRect(rc.left - g, rc.top - g, rc.right + g, rc.bottom + g,
                    r + g, r + g, GLOW);
        }
    }

    public static void body(Canvas c, RectF rc, float r, float d, float a, int tintA,
                            float fill, float fillA, float fr, float hi, boolean shadow,
                            boolean horiz) {
        int al = Math.round(255f * a);
        int tintColor = 0xFF101828;
        float tintMul = 1f;
        float hiK = heavy ? 1.3f : 0.8f;
        int[] gc = heavy ? new int[]{0x80FFFFFF, 0x33FFFFFF, 0x66FFFFFF}
                : new int[]{0x66FFFFFF, 0x26FFFFFF, 0x4DFFFFFF};
        int[] rimc = {0xE6FFFFFF, 0x2EFFFFFF, 0x99FFFFFF};
        if (theme == 1) {
            tintColor = 0xFF3A3F4B;
            tintMul = 2.2f;
            hiK = heavy ? 0.4f : 0.25f;
            gc = new int[]{0x30FFFFFF, 0x30FFFFFF, 0x30FFFFFF};
            rimc = new int[]{0x66FFFFFF, 0x33FFFFFF, 0x55FFFFFF};
        } else if (theme == 2) {
            tintColor = 0xFF0B0F18;
            tintMul = heavy ? 1.5f : 1f;
            hiK = heavy ? 0.7f : 0.45f;
            gc = new int[]{0x22FFFFFF, 0x0FFFFFFF, 0x1AFFFFFF};
            rimc = new int[]{0x80FFFFFF, 0x22FFFFFF, 0x55FFFFFF};
        } else if (theme == 3) {
            tintColor = 0xFF000000;
            tintMul = 3.4f;
            hiK = 0.2f;
            gc = new int[]{0x18FFFFFF, 0x08FFFFFF, 0x10FFFFFF};
            rimc = new int[]{0x70FFFFFF, 0x20FFFFFF, 0x50FFFFFF};
        }
        if (tint != 0) {
            tintColor = tint;
            tintMul *= 1.8f;
        }

        if (shadow && !eco) {
            SHADOW.setColor(0xFF000000);
            for (int i = 3; i >= 1; i--) {
                float g = i * d * 1.4f;
                SHADOW.setAlpha(Math.round(20f * a));
                c.drawRoundRect(rc.left - g, rc.top - g + d * 2.5f,
                        rc.right + g, rc.bottom + g + d * 2.5f, r + g, r + g, SHADOW);
            }
        }

        TINT.setColor(tintColor);
        TINT.setAlpha(Math.min(255, Math.round(tintA * tintMul * a)));
        c.drawRoundRect(rc, r, r, TINT);

        GLASS.setShader(new LinearGradient(rc.left, rc.top, rc.right, rc.bottom,
                gc, null, Shader.TileMode.CLAMP));
        GLASS.setAlpha(al);
        c.drawRoundRect(rc, r, r, GLASS);

        if (fill >= 0f && fillA > 0.01f) {
            CLIP.reset();
            CLIP.addRoundRect(rc, r, r, Path.Direction.CW);
            c.save();
            c.clipPath(CLIP);
            FILL.setAlpha(Math.round(255f * a * fillA));
            if (horiz) {
                float fx = rc.left + rc.width() * fill;
                FILL.setShader(new LinearGradient(rc.left, 0f, fx, 0f,
                        fillBot, fillTop, Shader.TileMode.CLAMP));
                c.drawRoundRect(rc.left - fr, rc.top, fx, rc.bottom, fr, fr, FILL);
            } else {
                float ft = rc.top + rc.height() * (1f - fill);
                FILL.setShader(new LinearGradient(0f, ft, 0f, rc.bottom,
                        fillTop, fillBot, Shader.TileMode.CLAMP));
                if (waveAmp > 0.01f && fill > 0.02f && fill < 0.98f) {
                    WAVE.reset();
                    int n = 10;
                    WAVE.moveTo(rc.left, rc.bottom + fr);
                    WAVE.lineTo(rc.left, ft);
                    for (int i = 1; i <= n; i++) {
                        float x = rc.left + rc.width() * i / n;
                        float y = ft + waveAmp * (float) Math.sin(wavePhase + 6.2832f * i / n);
                        WAVE.lineTo(x, y);
                    }
                    WAVE.lineTo(rc.right, rc.bottom + fr);
                    WAVE.close();
                    c.drawPath(WAVE, FILL);
                } else {
                    c.drawRoundRect(rc.left, ft, rc.right, rc.bottom + fr, fr, fr, FILL);
                }
            }
            c.restore();
        }

        float in = d * 2.4f;
        float hh = rc.height() * 0.42f;
        IN.set(rc.left + in, rc.top + in, rc.right - in, rc.top + in + hh);
        float ir = Math.max(0f, Math.min(r - in, hh / 2f));
        HI.setShader(new LinearGradient(0f, rc.top, 0f, rc.top + hh,
                0x99FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        HI.setAlpha(eco ? 0 : Math.min(255, Math.round(255f * a * hi * hiK)));
        c.drawRoundRect(IN, ir, ir, HI);

        RIM.setStyle(Paint.Style.STROKE);
        RIM.setStrokeWidth(1.3f * d);
        float half = RIM.getStrokeWidth() / 2f;
        IN.set(rc.left + half, rc.top + half, rc.right - half, rc.bottom - half);
        RIM.setShader(new LinearGradient(rc.left, rc.top, rc.right, rc.bottom,
                rimc, null, Shader.TileMode.CLAMP));
        RIM.setAlpha(al);
        float rr = Math.max(0f, r - half);
        c.drawRoundRect(IN, rr, rr, RIM);
    }
}
