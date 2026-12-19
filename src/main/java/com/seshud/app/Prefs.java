// Ses Paneli
package com.seshud.app;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {

    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    public static final int TOP = 0;
    public static final int MIDDLE = 1;
    public static final int BOTTOM = 2;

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

    public int side() {
        return get("side", LEFT);
    }

    public int vpos() {
        return get("vpos", TOP);
    }

    public int anim() {
        return get("anim", 1);
    }
}
