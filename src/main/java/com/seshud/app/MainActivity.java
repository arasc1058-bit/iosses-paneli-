/package com.seshud.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int p = dp(24);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p, p * 2, p, p);

        TextView title = new TextView(this);
        title.setText("iOS 27 Ses Paneli");
        title.setTextSize(26f);
        root.addView(title);

        TextView info = new TextView(this);
        info.setPadding(0, dp(16), 0, dp(16));
        info.setTextSize(16f);
        info.setText("Kurulum:\n\n"
                + "1) Aşağıdaki düğmeyle Erişilebilirlik ayarlarını aç.\n"
                + "2) İndirilen uygulamalar bölümünden \"iOS 27 Ses Paneli\"ni seçip aç.\n\n"
                + "Ayar gri ise ya da \"kısıtlı ayar\" uyarısı çıkarsa: Uygulama bilgisini aç, "
                + "sağ üstteki ⋮ menüsünden \"Kısıtlı ayarlara izin ver\"i seç, sonra 1. adıma dön.\n\n"
                + "Açınca telefonun ses tuşlarına bas.");
        root.addView(info);

        status = new TextView(this);
        status.setTextSize(18f);
        status.setPadding(0, 0, 0, dp(16));
        root.addView(status);

        Button b1 = new Button(this);
        b1.setText("Erişilebilirlik ayarlarını aç");
        b1.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(b1);

        Button b2 = new Button(this);
        b2.setText("Uygulama bilgisini aç (kısıtlı ayar için)");
        b2.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));
        root.addView(b2);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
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
