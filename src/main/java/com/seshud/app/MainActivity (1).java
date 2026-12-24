// Ses Paneli
package com.seshud.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String VERSION = "2.0";

    private Prefs prefs;
    private LinearLayout root;
    private TextView status;
    private PreviewView preview;
    private Ui.Seg sideSeg;
    private Ui.Sl vSlider;
    private Ui.Sl hSlider;
    private Ui.Sl sizeSlider;
    private LinearLayout portraitBox;
    private LinearLayout landBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new Prefs(this);
        int p = Ui.dp(this, 18);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p, p * 2, p, p * 2);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFF0B0A1A);
        sv.addView(root);
        setContentView(sv);

        root.addView(Ui.text(this, "iOS Ses Paneli", 30f, 0xFFFFFFFF));
        root.addView(Ui.text(this, "Sürüm " + VERSION + " · liquid glass ses paneli", 14f, 0xB3FFFFFF));

        buildSetup();
        buildPresets();
        buildLook();
        buildColors();
        buildBar();
        buildMotion();
        buildExtra();
        buildAbout();
    }

    private void buildSetup() {
        LinearLayout card = Ui.card(this, root, "Kurulum");
        status = Ui.text(this, "", 16f, 0xFF8FB8FF);
        card.addView(status);
        Ui.button(this, card, "Erişilebilirlik ayarlarını aç",
                v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        Ui.button(this, card, "Kısıtlı ayar için uygulama bilgisi",
                v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName()))));
        Ui.button(this, card, "Sessiz mod için Rahatsız Etme izni",
                v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
    }

    private void buildPresets() {
        LinearLayout card = Ui.card(this, root, "Hazır stiller");
        Ui.sub(this, card, "Dokununca tüm ayarlar o stile geçer, sonra istediğini değiştirebilirsin.");
        Ui.segment(this, card, new String[]{"Minimal", "Aurora", "Pil dostu"}, -1,
                v -> applyPreset(v));
    }

    private void applyPreset(int p) {
        String[] keys = {"themeBar", "themeMix", "intensity", "tint", "fillColor", "iconColor",
                "glow", "glowColor", "glowPower", "wave", "press", "anim", "barStyle",
                "showNum", "eco", "island", "openSpd", "closeSpd"};
        int[][] sets = {
                {1, 1, 0, 0, 0, 1, 0, 0, 60, 0, 0, 3, 2, 0, 0, 0, 100, 100},
                {0, 0, 1, 2, 1, 2, 1, 1, 70, 70, 60, 4, 0, 0, 0, 0, 100, 100},
                {1, 1, 0, 0, 0, 1, 0, 0, 60, 0, 0, 3, 0, 0, 1, 0, 100, 100}
        };
        for (int i = 0; i < keys.length; i++) prefs.set(keys[i], sets[p][i]);
        recreate();
    }

    private void buildLook() {
        LinearLayout card = Ui.card(this, root, "Görünüm");
        final String[] themes = {"Liquid", "Buzlu", "Şeffaf", "AMOLED"};
        Ui.sub(this, card, "Ses çubuğu teması");
        Ui.segment(this, card, themes, prefs.themeBar(), v -> {
            prefs.set("themeBar", v);
            preview.invalidate();
        });
        Ui.sub(this, card, "Karıştırıcı (mikser) teması");
        Ui.segment(this, card, themes, prefs.themeMix(), v -> prefs.set("themeMix", v));
        Ui.sub(this, card, "Cam yoğunluğu");
        Ui.segment(this, card, new String[]{"Hafif", "Yoğun"}, prefs.intensity(), v -> {
            prefs.set("intensity", v);
            preview.invalidate();
        });
    }

    private void buildColors() {
        LinearLayout card = Ui.card(this, root, "Renkler ve ışık");
        Ui.sub(this, card, "Cam rengi");
        Ui.chips(this, card, new String[]{"Varsayılan", "Mavi", "Mor", "Yeşil",
                "Kırmızı", "Turuncu", "Pembe", "Beyaz"}, prefs.tint(), 4, v -> {
            prefs.set("tint", v);
            preview.invalidate();
        });
        Ui.sub(this, card, "Dolgu rengi");
        Ui.chips(this, card, new String[]{"Beyaz", "Mavi", "Yeşil", "Turuncu", "Pembe", "Mor"},
                prefs.fillColor(), 3, v -> {
                    prefs.set("fillColor", v);
                    preview.invalidate();
                });
        Ui.sub(this, card, "Simge rengi");
        Ui.chips(this, card, new String[]{"Mavi", "Gri", "Beyaz", "Siyah"}, prefs.iconColor(), 4,
                v -> prefs.set("iconColor", v));
        Ui.toggle(this, card, "Kenar parıltısı", prefs.glow(), v -> {
            prefs.set("glow", v);
            preview.invalidate();
        });
        Ui.chips(this, card, new String[]{"Mavi", "Mor", "Yeşil", "Pembe", "Beyaz"},
                prefs.glowColor(), 5, v -> {
                    prefs.set("glowColor", v);
                    preview.invalidate();
                });
        Ui.slider(this, card, "Parıltı şiddeti", 0, 100, prefs.glowPower(), v -> {
            prefs.set("glowPower", v);
            preview.invalidate();
        });
        Ui.slider(this, card, "Sıvı dalga", 0, 100, prefs.wave(), v -> prefs.set("wave", v));
    }

    private void buildBar() {
        LinearLayout card = Ui.card(this, root, "Ses çubuğu");
        Ui.segment(this, card, new String[]{"Dikey", "Yatay"}, 0, v -> {
            preview.setLandscape(v == 1);
            portraitBox.setVisibility(v == 1 ? View.GONE : View.VISIBLE);
            landBox.setVisibility(v == 1 ? View.VISIBLE : View.GONE);
        });
        Ui.sub(this, card, "Çubuğu sürükleyerek taşıyabilirsin.");

        preview = new PreviewView(this, prefs);
        card.addView(preview, Ui.lp(this, -1, -2, 8f));
        preview.setOnChange(() -> {
            sideSeg.select(prefs.side());
            vSlider.set(prefs.vpct());
            hSlider.set(prefs.hpct());
        });

        sizeSlider = Ui.slider(this, card, "Panel boyutu", 30, 100, prefs.size(), v -> {
            prefs.set("size", v);
            preview.invalidate();
        });
        Ui.segment(this, card, new String[]{"%30", "%40", "%55"}, -1, v -> {
            int[] presets = {30, 40, 55};
            prefs.set("size", presets[v]);
            sizeSlider.set(presets[v]);
            preview.invalidate();
        });

        Ui.button(this, card, "Animasyonu oynat", v -> {
            VolumeService s = VolumeService.instance;
            if (s == null) {
                Toast.makeText(this, "Önce erişilebilirlik iznini aç", Toast.LENGTH_SHORT).show();
            } else {
                s.demo();
            }
        });

        portraitBox = new LinearLayout(this);
        portraitBox.setOrientation(LinearLayout.VERTICAL);
        card.addView(portraitBox);
        Ui.sub(this, portraitBox, "Yan taraf");
        sideSeg = Ui.segment(this, portraitBox, new String[]{"Sol", "Sağ"}, prefs.side(), v -> {
            prefs.set("side", v);
            preview.invalidate();
        });
        vSlider = Ui.slider(this, portraitBox, "Dikey konum", 0, 100, prefs.vpct(), v -> {
            prefs.set("vpct", v);
            preview.invalidate();
        });
        Ui.segment(this, portraitBox, new String[]{"Üst", "Orta", "Alt"}, -1, v -> {
            int[] presets = {8, 50, 92};
            prefs.set("vpct", presets[v]);
            vSlider.set(presets[v]);
            preview.invalidate();
        });

        landBox = new LinearLayout(this);
        landBox.setOrientation(LinearLayout.VERTICAL);
        landBox.setVisibility(View.GONE);
        card.addView(landBox);
        Ui.sub(this, landBox, "Yatay konum (telefon yan çevrilince)");
        Ui.segment(this, landBox, new String[]{"Sol", "Orta", "Sağ"}, -1, v -> {
            int[] presets = {0, 50, 100};
            prefs.set("hpct", presets[v]);
            hSlider.set(presets[v]);
            preview.invalidate();
        });
        hSlider = Ui.slider(this, landBox, "Yatay konum", 0, 100, prefs.hpct(), v -> {
            prefs.set("hpct", v);
            preview.invalidate();
        });
    }

    private void buildMotion() {
        LinearLayout card = Ui.card(this, root, "Hareket");
        Ui.sub(this, card, "Geçiş animasyonu");
        Ui.chips(this, card, new String[]{"Yumuşak", "Normal", "Hızlı", "Basit", "Zıplayan"},
                prefs.anim(), 3, v -> prefs.set("anim", v));
        Ui.slider(this, card, "Açılma hızı", 25, 300, prefs.openSpd(), v -> prefs.set("openSpd", v));
        Ui.slider(this, card, "Kapanma hızı", 25, 300, prefs.closeSpd(),
                v -> prefs.set("closeSpd", v));
        Ui.slider(this, card, "Düğme basış efekti", 0, 100, prefs.press(),
                v -> prefs.set("press", v));
    }

    private void buildExtra() {
        LinearLayout card = Ui.card(this, root, "Ekstra");
        Ui.sub(this, card, "Çubuk stili");
        Ui.segment(this, card, new String[]{"Otomatik", "Tam", "İnce"}, prefs.barStyle(),
                v -> prefs.set("barStyle", v));
        Ui.toggle(this, card, "Ses sayısını göster", prefs.showNum(), v -> prefs.set("showNum", v));
        Ui.toggle(this, card, "Ada modu (üstte ortada yatay hap)", prefs.island(), v -> {
            prefs.set("island", v);
            preview.invalidate();
        });
        Ui.toggle(this, card, "Pil dostu cam (gölge ve parlaklık kapalı)", prefs.eco(),
                v -> prefs.set("eco", v));
        Ui.sub(this, card, "Mikser nasıl açılsın");
        Ui.segment(this, card, new String[]{"Dokunarak", "Basılı tutarak"},
                prefs.longPress() ? 1 : 0, v -> prefs.set("mixOpen", v));
    }

    private void buildAbout() {
        LinearLayout card = Ui.card(this, root, "Hakkında");
        card.addView(Ui.text(this, "Sürüm " + VERSION + ". Ses tuşuna bas, çubuğa dokun ya da basılı "
                + "tut, mikser açılsın. Arka plan bulanıklığı ve uygulama bazlı ses ayarı bu "
                + "sürümde yok, ikisi de root ya da LSPosed gerektirir.", 13f, 0xB3FFFFFF));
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
}
