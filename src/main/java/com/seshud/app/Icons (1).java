// Ses Paneli
package com.seshud.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

public class Icons {

    public static int color = 0xFF3F6DF5;

    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint LINE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path SPEAKER = new Path();
    private static final Path[] WAVES = new Path[3];
    private static final Path BELL = new Path();
    private static final Path ALARM = new Path();
    private static final Path NOTIF = new Path();
    private static final Path VIBRATE = new Path();
    private static final Path SLASH = new Path();
    private static final Path MIXL = new Path();
    private static final Path MIXD = new Path();

    static {
        LINE.setStyle(Paint.Style.STROKE);
        LINE.setStrokeWidth(2f);
        LINE.setStrokeCap(Paint.Cap.ROUND);

        SPEAKER.moveTo(3f, 9.5f);
        SPEAKER.lineTo(7f, 9.5f);
        SPEAKER.lineTo(13f, 4.5f);
        SPEAKER.lineTo(13f, 21.5f);
        SPEAKER.lineTo(7f, 16.5f);
        SPEAKER.lineTo(3f, 16.5f);
        SPEAKER.close();

        for (int i = 0; i < 3; i++) WAVES[i] = new Path();
        WAVES[0].moveTo(16.5f, 10f);
        WAVES[0].quadTo(18.79f, 13f, 16.5f, 16f);
        WAVES[1].moveTo(19f, 7.5f);
        WAVES[1].quadTo(23.38f, 13f, 19f, 18.5f);
        WAVES[2].moveTo(21.5f, 5f);
        WAVES[2].quadTo(27.98f, 13f, 21.5f, 21f);

        BELL.moveTo(12f, 3f);
        BELL.cubicTo(8.7f, 3f, 6f, 5.7f, 6f, 9f);
        BELL.lineTo(6f, 13f);
        BELL.lineTo(4f, 16f);
        BELL.lineTo(20f, 16f);
        BELL.lineTo(18f, 13f);
        BELL.lineTo(18f, 9f);
        BELL.cubicTo(18f, 5.7f, 15.3f, 3f, 12f, 3f);
        BELL.close();
        BELL.addCircle(12f, 19.2f, 2f, Path.Direction.CW);

        ALARM.addCircle(12f, 13f, 7f, Path.Direction.CW);
        ALARM.moveTo(12f, 9f);
        ALARM.lineTo(12f, 13f);
        ALARM.lineTo(15f, 15f);
        ALARM.moveTo(4f, 5f);
        ALARM.lineTo(7f, 3f);
        ALARM.moveTo(20f, 5f);
        ALARM.lineTo(17f, 3f);

        NOTIF.addRoundRect(4f, 6f, 18f, 20f, 3f, 3f, Path.Direction.CW);
        NOTIF.addCircle(18f, 6f, 3f, Path.Direction.CW);

        VIBRATE.addRoundRect(8f, 4f, 16f, 20f, 2f, 2f, Path.Direction.CW);
        VIBRATE.moveTo(4f, 8f);
        VIBRATE.lineTo(4f, 16f);
        VIBRATE.moveTo(20f, 8f);
        VIBRATE.lineTo(20f, 16f);

        SLASH.moveTo(4f, 4f);
        SLASH.lineTo(20f, 20f);

        MIXL.moveTo(4f, 7f);
        MIXL.lineTo(20f, 7f);
        MIXL.moveTo(4f, 12f);
        MIXL.lineTo(20f, 12f);
        MIXL.moveTo(4f, 17f);
        MIXL.lineTo(20f, 17f);
        MIXD.addCircle(9f, 7f, 2.4f, Path.Direction.CW);
        MIXD.addCircle(15f, 12f, 2.4f, Path.Direction.CW);
        MIXD.addCircle(8f, 17f, 2.4f, Path.Direction.CW);
    }

    public static void draw(Canvas c, int kind, float cx, float cy, float size, int alpha, float level) {
        draw(c, kind, cx, cy, size, alpha, level, color);
    }

    public static void draw(Canvas c, int kind, float cx, float cy, float size, int alpha,
                            float level, int col) {
        float s = size / 24f;
        c.save();
        c.translate(cx - size / 2f, cy - size / 2f);
        c.scale(s, s);
        FILL.setColor(col);
        FILL.setAlpha(alpha);
        LINE.setColor(col);
        LINE.setAlpha(alpha);
        if (kind == 0 || kind == 4) {
            c.drawPath(SPEAKER, FILL);
            if (kind == 0) {
                float[] th = {0f, 0.33f, 0.66f};
                for (int i = 0; i < 3; i++) {
                    LINE.setAlpha(level > th[i] ? alpha : 0);
                    c.drawPath(WAVES[i], LINE);
                }
            } else {
                c.drawPath(SLASH, LINE);
            }
        } else if (kind == 1) {
            c.drawPath(BELL, FILL);
        } else if (kind == 2) {
            c.drawPath(ALARM, LINE);
        } else if (kind == 3) {
            c.drawPath(NOTIF, FILL);
        } else if (kind == 5) {
            c.drawPath(VIBRATE, LINE);
        } else if (kind == 7) {
            c.drawPath(MIXL, LINE);
            c.drawPath(MIXD, FILL);
        } else {
            c.drawPath(BELL, FILL);
            c.drawPath(SLASH, LINE);
        }
        c.restore();
    }
}
