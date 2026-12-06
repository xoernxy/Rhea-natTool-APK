package com.rhea.inattool;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Random;

public class InatService extends AccessibilityService {
    private static final String DISCORD = "com.discord";

    private static final String[] RENKLER = {"#8b5cf6", "#3b82f6", "#10b981", "#f59e0b", "#ec4899"};

    // Discord'un gönder butonunun olası erişilebilirlik adları
    private static final String[] GONDER = {"send", "send message", "gönder", "mesaj gönder", "mesajı gönder"};

    private final Handler isleyici = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private View buton, panel;
    private TextView denemeBtn;
    private boolean deneme = false;
    private final Random rastgele = new Random();
    private static final int ARALIK_MS = 700;

    @Override
    protected void onServiceConnected() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent olay) {
        guncelle();
    }

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        isleyici.removeCallbacksAndMessages(null);
        kaldir();
        super.onDestroy();
    }

    private int px(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    /** Klavye penceresi açıksa sınırlarını döndürür. */
    private Rect klavye() {
        for (AccessibilityWindowInfo w : getWindows()) {
            if (w.getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                Rect r = new Rect();
                w.getBoundsInScreen(r);
                return r;
            }
        }
        return null;
    }

    private AccessibilityNodeInfo discordKok() {
        for (AccessibilityWindowInfo w : getWindows()) {
            if (w.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
            AccessibilityNodeInfo kok = w.getRoot();
            if (kok != null && DISCORD.contentEquals(String.valueOf(kok.getPackageName()))) return kok;
        }
        return null;
    }

    private void guncelle() {
        if (wm == null) return;
        Rect k = klavye();
        if (discordKok() == null || (k == null && panel == null)) {
            kaldir();
            return;
        }
        if (panel != null || k == null) return;

        WindowManager.LayoutParams p = ayar(px(52), px(52));
        p.gravity = Gravity.TOP | Gravity.END;
        p.x = px(8);
        p.y = Math.max(0, k.top - px(100));
        if (buton == null) {
            ImageView img = new ImageView(this);
            img.setImageResource(R.drawable.logo);
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            img.setOnClickListener(v -> panelAc());
            buton = img;
            wm.addView(buton, p);
        } else {
            wm.updateViewLayout(buton, p);
        }
    }

    private WindowManager.LayoutParams ayar(int w, int h) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        // Üst konum hesabı ekranın en üstünden yapılsın
        p.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        return p;
    }

    private TextView kutu(String metin, String renk, View.OnClickListener tik) {
        TextView t = new TextView(this);
        t.setText(metin);
        t.setTextColor(Color.WHITE);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(renk));
        g.setCornerRadius(px(10));
        t.setBackground(g);
        t.setOnClickListener(tik);
        return t;
    }

    private void panelAc() {
        Rect k = klavye();
        int ekran = getResources().getDisplayMetrics().heightPixels;
        int yukseklik = k != null ? Math.max(k.height(), px(260)) : ekran * 2 / 5;
        kaldir();

        LinearLayout liste = new LinearLayout(this);
        liste.setOrientation(LinearLayout.VERTICAL);
        liste.setPadding(px(6), px(6), px(6), px(6));
        liste.addView(kutu("✕ Kapat", "#2a2e3d", v -> { kaldir(); guncelle(); }),
                new LinearLayout.LayoutParams(-1, px(40)));

        denemeBtn = kutu("DENEME", "#1b1e36", v -> denemeDegistir());
        denemeBtn.setTextColor(Color.parseColor("#ec4899"));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, px(40));
        dlp.setMargins(px(3), px(6), px(3), px(3));
        liste.addView(denemeBtn, dlp);
        final List<String> kelimeler = Kelimeler.yukle(this);

        LinearLayout satir = null;
        for (int i = 0; i < kelimeler.size(); i++) {
            if (i % 3 == 0) {
                satir = new LinearLayout(this);
                liste.addView(satir);
            }
            final String kelime = kelimeler.get(i);
            TextView t = kutu(kelime, "#1e212c", v -> gonder(kelime));
            t.setTextColor(Color.parseColor(RENKLER[i % RENKLER.length]));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, px(44), 1);
            lp.setMargins(px(3), px(3), px(3), px(3));
            satir.addView(t, lp);
        }

        ScrollView kaydir = new ScrollView(this);
        kaydir.setBackgroundColor(Color.parseColor("#0e0f14"));
        kaydir.addView(liste);

        WindowManager.LayoutParams p = ayar(-1, yukseklik);
        p.gravity = Gravity.BOTTOM;
        panel = kaydir;
        wm.addView(panel, p);
    }

    private final Runnable dongu = new Runnable() {
        @Override public void run() {
            if (!deneme) return;
            List<String> k = Kelimeler.yukle(InatService.this);
            if (!k.isEmpty()) gonder(k.get(rastgele.nextInt(k.size())));
            isleyici.postDelayed(this, ARALIK_MS);
        }
    };

    private void denemeDegistir() {
        deneme = !deneme;
        if (denemeBtn != null) denemeBtn.setText(deneme ? "DURDUR" : "DENEME");
        isleyici.removeCallbacks(dongu);
        if (deneme) isleyici.post(dongu);
    }

    private void kaldir() {
        deneme = false;
        isleyici.removeCallbacks(dongu);
        if (buton != null) { wm.removeView(buton); buton = null; }
        if (panel != null) { wm.removeView(panel); panel = null; }
    }

    private void gonder(String mesaj) {
        AccessibilityNodeInfo kok = discordKok();
        AccessibilityNodeInfo giris = kok == null ? null
                : kok.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (giris == null || !giris.isEditable()) {
            uyar("Önce Discord'da mesaj kutusuna dokun");
            return;
        }
        Bundle veri = new Bundle();
        veri.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, mesaj);
        if (!giris.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, veri)) {
            uyar("Mesaj yazılamadı");
            return;
        }
        // Gönder butonu yazı girilince belirdiği için kısa süre bekle
        isleyici.postDelayed(this::gonderBas, 200);
    }

    private void gonderBas() {
        AccessibilityNodeInfo kok = discordKok();
        if (kok == null) return;
        if (tikla(kok)) return;
        AccessibilityNodeInfo giris = kok.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (Build.VERSION.SDK_INT >= 30 && giris != null && giris.performAction(
                AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId())) return;
        uyar("Gönder butonu bulunamadı");
    }

    private boolean tikla(AccessibilityNodeInfo n) {
        if (n == null) return false;
        CharSequence ad = n.getContentDescription();
        if (ad != null && !n.isEditable()) {
            for (String s : GONDER) {
                if (s.equalsIgnoreCase(ad.toString().trim())
                        && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
            }
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            if (tikla(n.getChild(i))) return true;
        }
        return false;
    }

    private void uyar(String metin) {
        Toast.makeText(this, metin, Toast.LENGTH_SHORT).show();
    }
}
