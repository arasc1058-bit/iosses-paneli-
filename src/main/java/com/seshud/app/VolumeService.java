// Ses Paneli
package com.seshud.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class VolumeService extends AccessibilityService {

    private static final int[] STREAMS = {
            AudioManager.STREAM_MUSIC,
            AudioManager.STREAM_RING,
            AudioManager.STREAM_ALARM,
            AudioManager.STREAM_NOTIFICATION
    };

    private AudioManager am;
    private WindowManager wm;
    private HudView hud;
    private Prefs prefs;
    private WindowManager.LayoutParams lp;
    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean attached = false;
    private boolean visible = false;
    private boolean panelOpen = false;
    private boolean holdActive = false;
    private int holdDir = AudioManager.ADJUST_RAISE;
    private int holdCount = 0;
    private int lastSig = -1;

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
            panelOpen = false;
            hud.setShown(false);
            h.postDelayed(remove, 1200);
        }
    };

    private final Runnable shrink = new Runnable() {
        @Override
        public void run() {
            hud.setOpen(false);
            h.postDelayed(hide, 1600);
        }
    };

    private final Runnable panelIdle = new Runnable() {
        @Override
        public void run() {
            closeAll();
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        am = (AudioManager) getSystemService(AUDIO_SERVICE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = new Prefs(this);

        hud = new HudView(this);
        hud.setListener(new HudView.Listener() {
            @Override
            public void onDragStart() {
                cancelTimers();
                visible = true;
            }

            @Override
            public void onDrag(float level) {
                setStream(AudioManager.STREAM_MUSIC, level);
            }

            @Override
            public void onDragEnd() {
                restartIdle();
            }

            @Override
            public void onTap() {
                openPanel();
            }

            @Override
            public void onOutside() {
                if (visible) closeAll();
            }

            @Override
            public void onStream(int index, float level) {
                setStream(STREAMS[index], level);
            }

            @Override
            public void onStreamEnd() {
                restartIdle();
            }
        });

        lp = new WindowManager.LayoutParams(
                dp(62), dp(210),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                PixelFormat.TRANSLUCENT);
    }

    private void applyPrefs() {
        boolean right = prefs.side() == Prefs.RIGHT;
        int pos = prefs.vpos();
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int winH = dp(210);
        hud.setRight(right);
        hud.setStyle(prefs.anim());
        lp.gravity = Gravity.TOP | (right ? Gravity.RIGHT : Gravity.LEFT);
        lp.x = 0;
        if (pos == Prefs.TOP) {
            lp.y = dp(80);
        } else if (pos == Prefs.MIDDLE) {
            lp.y = (dm.heightPixels - winH) / 2;
        } else {
            lp.y = dm.heightPixels - winH - dp(100);
        }
        lp.width = panelOpen ? dp(300) : dp(62);
        lp.height = winH;
        if (attached) wm.updateViewLayout(hud, lp);
    }

    private void checkPrefs() {
        int sig = prefs.side() * 100 + prefs.vpos() * 10 + prefs.anim();
        if (sig != lastSig) {
            lastSig = sig;
            applyPrefs();
        }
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
        checkPrefs();
        boolean first = !visible;
        cancelTimers();
        attach();
        visible = true;
        if (panelOpen) {
            hud.setStreams(levels());
            h.postDelayed(panelIdle, 4000);
            return;
        }
        hud.setLevel(currentLevel(), !first);
        hud.setShown(true);
        if (first) {
            hud.setOpen(true);
            h.postDelayed(shrink, 1800);
        } else {
            hud.setOpen(false);
            h.postDelayed(hide, 1600);
        }
    }

    private float level(int stream) {
        int max = Math.max(1, am.getStreamMaxVolume(stream));
        return am.getStreamVolume(stream) / (float) max;
    }

    private float currentLevel() {
        return level(AudioManager.STREAM_MUSIC);
    }

    private float[] levels() {
        float[] v = new float[4];
        for (int i = 0; i < 4; i++) v[i] = level(STREAMS[i]);
        return v;
    }

    private void setStream(int stream, float level) {
        int max = am.getStreamMaxVolume(stream);
        try {
            am.setStreamVolume(stream, Math.round(level * max), 0);
        } catch (SecurityException ignored) {
        }
    }

    private void openPanel() {
        if (!attached || panelOpen) return;
        cancelTimers();
        panelOpen = true;
        visible = true;
        lp.width = dp(300);
        wm.updateViewLayout(hud, lp);
        hud.setStreams(levels());
        hud.setShown(true);
        hud.setOpen(true);
        hud.setPanel(true);
        h.postDelayed(panelIdle, 4000);
    }

    private void closeAll() {
        cancelTimers();
        panelOpen = false;
        hud.setPanel(false);
        h.postDelayed(hide, 250);
    }

    private void restartIdle() {
        cancelTimers();
        if (panelOpen) {
            h.postDelayed(panelIdle, 4000);
        } else {
            h.postDelayed(shrink, 1200);
        }
    }

    private void cancelTimers() {
        h.removeCallbacks(shrink);
        h.removeCallbacks(hide);
        h.removeCallbacks(remove);
        h.removeCallbacks(panelIdle);
    }

    private void attach() {
        if (!attached) {
            applyPrefs();
            wm.addView(hud, lp);
            attached = true;
        } else if (!panelOpen && lp.width != dp(62)) {
            lp.width = dp(62);
            wm.updateViewLayout(hud, lp);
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
