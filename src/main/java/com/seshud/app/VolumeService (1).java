// Ses Paneli
package com.seshud.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class VolumeService extends AccessibilityService {

    public static VolumeService instance;

    private static final int[] STREAMS = {
            AudioManager.STREAM_MUSIC,
            AudioManager.STREAM_RING,
            AudioManager.STREAM_ALARM,
            AudioManager.STREAM_NOTIFICATION,
            AudioManager.STREAM_SYSTEM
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
    private boolean panelWindow = false;
    private boolean land = false;
    private boolean rotated = false;
    private boolean holdActive = false;
    private int holdDir = AudioManager.ADJUST_RAISE;
    private int holdCount = 0;
    private int lastVol = 0;
    private String lastSig = "";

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
        instance = this;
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
                if (panelOpen) closeAll();
            }

            @Override
            public void onStream(int index, float level) {
                setStream(STREAMS[index], level);
            }

            @Override
            public void onStreamEnd() {
                restartIdle();
            }

            @Override
            public void onMute() {
                toggleMute();
            }

            @Override
            public void onMode(int mode) {
                setMode(mode);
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

    public void demo() {
        h.post(new Runnable() {
            @Override
            public void run() {
                if (hud == null) return;
                panelOpen = false;
                checkPrefs();
                cancelTimers();
                attach();
                visible = true;
                hud.setLevel(currentLevel(), false);
                hud.setShown(true);
                hud.setOpen(true);
                h.postDelayed(shrink, 1800);
            }
        });
    }

    private int sc(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density * prefs.scale());
    }

    private void applyPrefs() {
        rotated = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        land = rotated || prefs.island();
        hud.configure(prefs, land);
        place(panelOpen);
    }

    private void place(boolean pan) {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        boolean right = prefs.side() == Prefs.RIGHT;
        int panW = sc(300);
        int panH = sc(310);
        int pillW = land ? panW : sc(62);
        int pillH = land ? sc(80) : sc(210);
        lp.width = pan ? panW : pillW;
        lp.height = pan ? panH : pillH;
        int baseY;
        if (land) {
            lp.gravity = Gravity.TOP | Gravity.LEFT;
            boolean isl = prefs.island() && !rotated;
            lp.x = isl ? (dm.widthPixels - panW) / 2
                    : Math.round((dm.widthPixels - panW) * prefs.hpct() / 100f);
            baseY = isl ? sc(4) : sc(8);
        } else {
            lp.gravity = Gravity.TOP | (right ? Gravity.RIGHT : Gravity.LEFT);
            lp.x = 0;
            baseY = Math.round((dm.heightPixels - pillH) * prefs.vpct() / 100f);
        }
        int y = baseY;
        if (pan) y = Math.max(0, Math.min(baseY, dm.heightPixels - panH));
        lp.y = y;
        hud.setShift(pan ? baseY - y : 0);
        panelWindow = pan;
        if (attached) wm.updateViewLayout(hud, lp);
    }

    private void checkPrefs() {
        boolean nowLand = getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        String sig = prefs.signature() + nowLand;
        if (!sig.equals(lastSig)) {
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
        hud.pulse();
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
        int bs = prefs.barStyle();
        if (bs == 1) {
            hud.setOpen(true);
            h.postDelayed(hide, 2200);
        } else if (bs == 2) {
            hud.setOpen(false);
            h.postDelayed(hide, 1600);
        } else if (first) {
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
        float[] v = new float[5];
        for (int i = 0; i < 5; i++) v[i] = level(STREAMS[i]);
        return v;
    }

    private int modeNow() {
        int rm = am.getRingerMode();
        return rm == AudioManager.RINGER_MODE_NORMAL ? 0
                : rm == AudioManager.RINGER_MODE_VIBRATE ? 1 : 2;
    }

    private void setStream(int stream, float level) {
        int max = am.getStreamMaxVolume(stream);
        try {
            am.setStreamVolume(stream, Math.round(level * max), 0);
        } catch (SecurityException ignored) {
        }
    }

    private void toggleMute() {
        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (cur > 0) {
            lastVol = cur;
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
        } else {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, lastVol > 0 ? lastVol : max / 2, 0);
        }
        hud.setLevel(currentLevel(), true);
        restartIdle();
    }

    private void setMode(int mode) {
        int rm = mode == 0 ? AudioManager.RINGER_MODE_NORMAL
                : mode == 1 ? AudioManager.RINGER_MODE_VIBRATE
                : AudioManager.RINGER_MODE_SILENT;
        try {
            am.setRingerMode(rm);
        } catch (SecurityException ex) {
            Toast.makeText(this, "Sessiz mod için Rahatsız Etme erişimi gerekli. "
                    + "Uygulamayı açıp izin ver.", Toast.LENGTH_LONG).show();
        }
        hud.setMode(modeNow());
    }

    private void openPanel() {
        if (!attached || panelOpen) return;
        cancelTimers();
        panelOpen = true;
        visible = true;
        place(true);
        hud.setStreams(levels());
        hud.setMode(modeNow());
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
        } else if (prefs.barStyle() == 0) {
            h.postDelayed(shrink, 1200);
        } else {
            h.postDelayed(hide, 1600);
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
        } else if (!panelOpen && panelWindow) {
            place(false);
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
        instance = null;
        holdActive = false;
        h.removeCallbacksAndMessages(null);
        detach();
        return super.onUnbind(intent);
    }
}
