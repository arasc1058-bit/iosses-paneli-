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
