// Ses Paneli
package com.seshud.app;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    public static final int LEFT = 0;
    public static final int RIGHT = 1;

    private final SharedPreferences sp;

    public Prefs(Context c) {
        sp = c.getSharedPreferences("ses_paneli", Context.MODE_PRIVATE);
    }

    public int get(String key, int def) {
        return sp.getInt(key, def);
    }

    public void set(String key, int value) {
        sp.edit().putInt(key, value).apply();
    }

    public int side() { return get("side", LEFT); }

    public int vpct() { return get("vpct", 8); }

    public int hpct() { return get("hpct", 50); }

    public int size() { return get("size", 55); }

    public int anim() { return get("anim", 1); }

    public int barStyle() { return get("barStyle", 0); }

    public int themeBar() { return get("themeBar", 0); }

    public int themeMix() { return get("themeMix", 0); }

    public int intensity() { return get("intensity", 0); }

    public int iconColor() { return get("iconColor", 0); }

    public boolean showNum() { return get("showNum", 0) == 1; }

    public boolean longPress() { return get("mixOpen", 0) == 1; }

    public float scale() { return size() / 55f; }

    public int tint() { return get("tint", 0); }

    public int fillColor() { return get("fillColor", 0); }

    public boolean glow() { return get("glow", 0) == 1; }

    public int glowColor() { return get("glowColor", 0); }

    public int glowPower() { return get("glowPower", 60); }

    public int wave() { return get("wave", 40); }

    public int press() { return get("press", 40); }

    public int openSpd() { return get("openSpd", 100); }

    public int closeSpd() { return get("closeSpd", 100); }

    public boolean island() { return get("island", 0) == 1; }

    public boolean eco() { return get("eco", 0) == 1; }

    public String signature() {
        return String.valueOf(sp.getAll());
    }
}
