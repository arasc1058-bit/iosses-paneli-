// Ses Paneli
package com.seshud.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private Prefs prefs;
    private LinearLayout root;
    private int groups = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        int p = dp(24);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p, p * 2, p, p);

        TextView title = new TextView(this);
        title.setText("iOS 27 Ses Paneli");
        title.setTextSize(26f);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(18f);
        status.setPadding(0, dp(12), 0, dp(12));
        root.addView(status);

        Button b1 = new Button(this);
        b1.setText("Erişilebilirlik ayarlarını aç");
        b1.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(b1);

        Button b2 = new Button(this);
        b2.setText("Kısıtlı ayar için uygulama bilgisi");
        b2.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));
        root.addView(b2);

        addChoice("Panel yan tarafı", "side", new String[]{"Sol", "Sağ"});
        addChoice("Panel yüksekliği", "vpos", new String[]{"Üst", "Orta", "Alt"});
        addChoice("Geçiş", "anim", new String[]{"Yumuşak", "Normal", "Hızlı", "Basit"});

        TextView tip = new TextView(this);
        tip.setPadding(0, dp(16), 0, 0);
        tip.setText("Ses tuşuna bas, çıkan çubuğa dokununca medya, zil, alarm ve bildirim sesleri açılır.");
        root.addView(tip);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private void addChoice(String title, final String key, String[] labels) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(18f);
        t.setPadding(0, dp(20), 0, dp(4));
        root.addView(t);

        final int base = (++groups) * 10;
        RadioGroup g = new RadioGroup(this);
        for (int i = 0; i < labels.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setId(base + i + 1);
            rb.setText(labels[i]);
            g.addView(rb);
        }
        g.check(base + prefs.get(key, key.equals("anim") ? 1 : 0) + 1);
        g.setOnCheckedChangeListener((grp, id) -> prefs.set(key, id - base - 1));
        root.addView(g);
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(isEnabled() ? "Durum: Açık ✓" : "Durum: Kapalı");
    }

    private boolean isEnabled() {
        String s = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (s == null) return false;
        ComponentName cn = new ComponentName(this, VolumeService.class);
        return s.contains(cn.flattenToString()) || s.contains(cn.flattenToShortString());
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
