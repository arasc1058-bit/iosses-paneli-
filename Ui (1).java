// Ses Paneli
package com.seshud.app;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class Ui {

    public interface IntCb {
        void on(int v);
    }

    public static final int SEL = 0xFF3A5F8F;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable box(Context c, int color, float radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radius));
        if (stroke != 0) g.setStroke(dp(c, 1f), stroke);
        return g;
    }

    public static LinearLayout.LayoutParams lp(Context c, int w, int h, float top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(0, dp(c, top), 0, 0);
        return p;
    }

    public static TextView text(Context c, String s, float size, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    public static LinearLayout card(Context c, LinearLayout parent, String title) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 16);
        card.setPadding(p, p, p, p);
        card.setBackground(box(c, 0x1FFFFFFF, 20f, 0x22FFFFFF));
        parent.addView(card, lp(c, MATCH, WRAP, 14f));
        card.addView(text(c, title, 19f, 0xFFFFFFFF));
        return card;
    }

    public static void sub(Context c, LinearLayout parent, String s) {
        parent.addView(text(c, s, 13f, 0xB3FFFFFF), lp(c, MATCH, WRAP, 14f));
    }

    public static Button button(Context c, LinearLayout parent, String label,
                                View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackground(box(c, 0x33FFFFFF, 14f, 0x22FFFFFF));
        b.setOnClickListener(l);
        parent.addView(b, lp(c, MATCH, WRAP, 10f));
        return b;
    }

    public static Switch toggle(Context c, LinearLayout parent, String title, boolean on,
                                final IntCb cb) {
        Switch s = new Switch(c);
        s.setText(title);
        s.setTextSize(15f);
        s.setTextColor(0xFFFFFFFF);
        s.setChecked(on);
        s.setPadding(0, dp(c, 8), 0, dp(c, 4));
        s.setOnCheckedChangeListener((b, checked) -> cb.on(checked ? 1 : 0));
        parent.addView(s, lp(c, MATCH, WRAP, 8f));
        return s;
    }

    public static class Seg {
        private final Context c;
        private final TextView[] tv;

        Seg(Context c, TextView[] tv) {
            this.c = c;
            this.tv = tv;
        }

        public void select(int i) {
            for (int k = 0; k < tv.length; k++) {
                tv[k].setBackground(box(c, k == i ? SEL : 0, 12f, 0));
                tv[k].setTextColor(k == i ? 0xFFFFFFFF : 0xB3FFFFFF);
            }
        }
    }

    public static Seg segment(Context c, LinearLayout parent, String[] labels,
                              int selected, IntCb cb) {
        return chips(c, parent, labels, selected, labels.length, cb);
    }

    public static Seg chips(final Context c, LinearLayout parent, String[] labels,
                            int selected, int cols, final IntCb cb) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(box(c, 0x33000000, 14f, 0));
        int pad = dp(c, 3);
        box.setPadding(pad, pad, pad, pad);
        parent.addView(box, lp(c, MATCH, WRAP, 8f));
        final TextView[] tv = new TextView[labels.length];
        final Seg seg = new Seg(c, tv);
        LinearLayout row = null;
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            if (i % cols == 0) {
                row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                box.addView(row);
            }
            TextView t = new TextView(c);
            t.setText(labels[i]);
            t.setTextSize(13f);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, dp(c, 10), 0, dp(c, 10));
            t.setOnClickListener(v -> {
                seg.select(idx);
                cb.on(idx);
            });
            row.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
            tv[i] = t;
        }
        int rest = labels.length % cols;
        if (rest != 0) {
            for (int k = rest; k < cols; k++) {
                row.addView(new View(c), new LinearLayout.LayoutParams(0, WRAP, 1f));
            }
        }
        seg.select(selected);
        return seg;
    }

    public static class Sl {
        private final SeekBar bar;
        private final TextView val;
        private final int min;
        private boolean quiet = false;

        Sl(SeekBar bar, TextView val, int min) {
            this.bar = bar;
            this.val = val;
            this.min = min;
        }

        public void set(int v) {
            quiet = true;
            bar.setProgress(v - min);
            val.setText(v + "%");
            quiet = false;
        }
    }

    public static Sl slider(Context c, LinearLayout parent, String title, final int min,
                            int max, int value, final IntCb cb) {
        LinearLayout head = new LinearLayout(c);
        head.setOrientation(LinearLayout.HORIZONTAL);
        parent.addView(head, lp(c, MATCH, WRAP, 14f));
        head.addView(text(c, title, 15f, 0xFFFFFFFF), new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView v = text(c, value + "%", 15f, 0xFF8FB8FF);
        head.addView(v);
        SeekBar bar = new SeekBar(c);
        bar.setMax(max - min);
        bar.setProgress(value - min);
        parent.addView(bar, lp(c, MATCH, WRAP, 4f));
        final Sl sl = new Sl(bar, v, min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (sl.quiet) return;
                sl.val.setText((p + min) + "%");
                cb.on(p + min);
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
            }
        });
        return sl;
    }
}
