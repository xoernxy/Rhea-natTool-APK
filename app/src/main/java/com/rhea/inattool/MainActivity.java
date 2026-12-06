package com.rhea.inattool;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout liste;
    private EditText giris;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView yazi(String metin, int boyut, String renk) {
        TextView t = new TextView(this);
        t.setText(metin);
        t.setTextSize(boyut);
        t.setTextColor(Color.parseColor(renk));
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView kaydir = new ScrollView(this);
        kaydir.setBackgroundColor(Color.parseColor("#0e0f14"));
        LinearLayout kok = new LinearLayout(this);
        kok.setOrientation(LinearLayout.VERTICAL);
        kok.setPadding(dp(20), dp(28), dp(20), dp(28));
        kaydir.addView(kok);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(96), dp(96));
        llp.gravity = Gravity.CENTER_HORIZONTAL;
        kok.addView(logo, llp);

        TextView baslik = yazi("Rhea İnat Tool", 26, "#ffffff");
        baslik.setGravity(Gravity.CENTER);
        kok.addView(baslik);

        kok.addView(yazi("\n1. İzin ver butonuna bas\n2. Erişilebilirlikte Rhea İnat Tool'u aç\n"
                + "3. Discord'da mesaj kutusuna dokun\n4. Klavyenin üstündeki logoya bas\n", 15, "#e8e9f0"));

        Button izin = new Button(this);
        izin.setText("İzin ver");
        izin.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        kok.addView(izin);

        TextView kb = yazi("\nKelimeler", 20, "#ffffff");
        kok.addView(kb);

        LinearLayout ekle = new LinearLayout(this);
        ekle.setOrientation(LinearLayout.HORIZONTAL);
        giris = new EditText(this);
        giris.setHint("Yeni kelime");
        giris.setHintTextColor(Color.parseColor("#888db0"));
        giris.setTextColor(Color.WHITE);
        giris.setSingleLine(true);
        ekle.addView(giris, new LinearLayout.LayoutParams(0, -2, 1));
        Button ekleBtn = new Button(this);
        ekleBtn.setText("Ekle");
        ekleBtn.setOnClickListener(v -> kelimeEkle());
        ekle.addView(ekleBtn);
        kok.addView(ekle);

        liste = new LinearLayout(this);
        liste.setOrientation(LinearLayout.VERTICAL);
        kok.addView(liste);

        setContentView(kaydir);
        yenile();
    }

    private void kelimeEkle() {
        String k = giris.getText().toString().trim();
        if (k.isEmpty()) return;
        List<String> l = Kelimeler.yukle(this);
        if (!l.contains(k)) {
            l.add(k);
            Kelimeler.kaydet(this, l);
        }
        giris.setText("");
        yenile();
    }

    private void yenile() {
        liste.removeAllViews();
        for (final String k : Kelimeler.yukle(this)) {
            LinearLayout satir = new LinearLayout(this);
            satir.setOrientation(LinearLayout.HORIZONTAL);
            satir.setGravity(Gravity.CENTER_VERTICAL);
            TextView t = yazi(k, 16, "#e8e9f0");
            satir.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            Button sil = new Button(this);
            sil.setText("Sil");
            sil.setOnClickListener(v -> {
                List<String> l = Kelimeler.yukle(this);
                l.remove(k);
                Kelimeler.kaydet(this, l);
                yenile();
            });
            satir.addView(sil);
            liste.addView(satir);
        }
    }
}
