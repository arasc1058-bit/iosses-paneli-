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
    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false;
        }
        if (am == null || hud == null || am.getMode() != AudioManager.MODE_NORMAL) {
            return false;
        }
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            if (e.getRepeatCount() == 0) {
                holdDir = code == KeyEvent.KEYCODE_VOLUME_UP
                        ? AudioManager.ADJUST_RAISE
                        : AudioManager.ADJUST_LOWER;
                holdActive = true;
                holdCount = 0;
                h.removeCallbacks(repeat);
                bump();
                h.postDelayed(repeat, 400);
            }
        } else if (e.getAction() == KeyEvent.ACTION_UP) {
            stopHold();
        }
        return true;
    }

    private void stopHold() {
        holdActive = false;
        h.removeCallbacks(repeat);
    }

    private void bump() {
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, holdDir, 0);
        onPress();
    }

    private void onPress() {
        boolean first = !visible;
        cancelTimers();
        attach();
        visible = true;
        hud.setLevel(currentLevel(), !first);
        hud.setShown(true);
        if (first) {
            hud.setOpen(true);
            setTouchable(true);
            h.postDelayed(shrink, 1200);
        } else {
            hud.setOpen(false);
            setTouchable(false);
            h.postDelayed(hide, 1600);
        }
    }

    private float currentLevel() {
        int max = Math.max(1, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        return am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) max;
    }

    private void cancelTimers() {
        h.removeCallbacks(shrink);
        h.removeCallbacks(hide);
        h.removeCallbacks(remove);
    }

    private void attach() {
        if (!attached) {
            wm.addView(hud, lp);
            attached = true;
        }
    }

    private void detach() {
        if (attached && hud != null) {
            try {
                wm.removeView(hud);
            } catch (IllegalArgumentException ignored) {
            }
            attached = false;
        }
    }

    private void setTouchable(boolean touchable) {
        if (!attached) return;
        if (touchable) {
            lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        } else {
            lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        }
        wm.updateViewLayout(hud, lp);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        stopHold();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        holdActive = false;
        h.removeCallbacksAndMessages(null);
        detach();
        return super.onUnbind(intent);
    }
}
