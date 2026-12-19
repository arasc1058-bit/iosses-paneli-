// Ses Paneli
package com.seshud.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class VolumeService extends AccessibilityService {

    private AudioManager am;
    private WindowManager wm;
    private HudView hud;
    private WindowManager.LayoutParams lp;
    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean attached = false;
    private boolean visible = false;
    private boolean holdActive = false;
    private int holdDir = AudioManager.ADJUST_RAISE;
    private int holdCount = 0;

    private final Runnable repeat = new Runnable() {
        @Override
        public void run() {
            if (!holdActive) return;
            holdCount++;
            if (holdCount > 400) {
                holdActive = false;
                return;
            }
            bump();
            h.postDelayed(this, 70);
        }
    };

    private final Runnable remove = new Runnable() {
        @Override
        public void run() {
            detach();
        }
    };

    private final Runnable hide = new Runnable() {
        @Override
        public void run() {
            visible = false;
            hud.setShown(false);
            h.postDelayed(remove, 800);
        }
    };

    private final Runnable shrink = new Runnable() {
        @Override
        public void run() {
            hud.setOpen(false);
            setTouchable(false);
            h.postDelayed(hide, 1600);
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        am = (AudioManager) getSystemService(AUDIO_SERVICE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        hud = new HudView(this);
        hud.setListener(new HudView.Listener() {
            @Override
            public void onDragStart() {
                cancelTimers();
                visible = true;
            }

            @Override
            public void onDrag(float level) {
                int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(level * max), 0);
            }

            @Override
            public void onDragEnd() {
                h.postDelayed(shrink, 1200);
            }
        });

        lp = new WindowManager.LayoutParams(
                dp(62), dp(190),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 0;
        lp.y = dp(110);
    }
