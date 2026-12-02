package com.finpro.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Pemuat dan penggambar semua gambar dari assets/images/NAMA.png (NAMA boleh pakai subfolder, mis. "ui/panel_header").
 * Kode TIDAK pernah menggambar panel/tombol/bar sendiri. Kalau gambarnya belum ada:
 *  - SHOW_PLACEHOLDERS = true  : tampil garis penanda tipis + nama file + ukuran (alat bantu saat kamu menggambar)
 *  - SHOW_PLACEHOLDERS = false : tidak digambar sama sekali (setel false kalau semua gambar sudah jadi)
 * Gambar yang belum ada juga dicetak SEKALI ke console: "[ART] belum ada: ...".
 */
public class Art implements Disposable {
    public static final boolean SHOW_PLACEHOLDERS = true;

    private static final Color PH_LINE = new Color(1f, 0.25f, 0.85f, 1f);
    private static final Color PH_FILL = new Color(1f, 0.25f, 0.85f, 0.55f);
    private static final Color PH_BG = new Color(0.12f, 0.12f, 0.14f, 1f);

    private final Map<String, Texture> cache = new HashMap<>();
    private final Set<String> missing = new HashSet<>();
    private final Set<String> reported = new HashSet<>();
    private final TextureRegion region = new TextureRegion();

    // ---------- pemuatan ----------

    /** Texture bernama itu, atau null kalau filenya belum ada. */
    public Texture get(String name) {
        if (name == null || missing.contains(name)) return null;
        Texture t = cache.get(name);
        if (t != null) return t;
        try {
            FileHandle fh = Gdx.files.internal("images/" + name + ".png");
            if (!fh.exists()) {
                missing.add(name);
                return null;
            }
            t = new Texture(fh);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest); // pixel art tetap tajam
            cache.put(name, t);
            return t;
        } catch (RuntimeException e) {
            missing.add(name);
            return null;
        }
    }

    public boolean has(String name) { return get(name) != null; }

    private void report(String name, float w, float h) {
        if (reported.add(name)) {
            System.out.println("[ART] belum ada: images/" + name + ".png  (" + Math.round(w) + "x" + Math.round(h) + ")");
        }
    }

    // ---------- gambar ----------

    /** Latar layar penuh (1280x720). */
    public void background(Ui ui, String name) {
        Texture t = get(name);
        if (t != null) {
            ui.batch.draw(t, 0, 0, Ui.W, Ui.H);
            return;
        }
        report(name, Ui.W, Ui.H);
        if (SHOW_PLACEHOLDERS) {
            ui.rect(0, 0, Ui.W, Ui.H, PH_BG);
            ui.text(ui.small, "images/" + name + ".png  1280x720", 10, Ui.H - 6, PH_LINE);
        }
    }

    /** Gambar apa saja (panel, karakter, ikon) pada posisi dan ukuran tertentu. */
    public void image(Ui ui, String name, float x, float y, float w, float h) {
        Texture t = get(name);
        if (t != null) {
            ui.batch.draw(t, x, y, w, h);
        } else {
            placeholder(ui, name, x, y, w, h, PH_LINE);
        }
    }

    public void image(Ui ui, String name, UiLayout.R r) { image(ui, name, r.x(), r.y(), r.w(), r.h()); }

    /** Garis penanda untuk gambar yang belum ada (hanya kalau SHOW_PLACEHOLDERS). */
    public void placeholder(Ui ui, String name, float x, float y, float w, float h, Color color) {
        report(name, w, h);
        if (!SHOW_PLACEHOLDERS) return;
        ui.outline(x, y, w, h, color, 2);
        if (h >= 24 && w >= 60) {
            ui.text(ui.small, name + " " + Math.round(w) + "x" + Math.round(h), x + 6, y + h - 6, color);
        }
    }

    /**
     * Bar: gambar frame, lalu gambar isi yang DIPOTONG (bukan diperkecil) sesuai fraction 0..1.
     * Isi digambar di dalam frame dengan jarak UiLayout.BAR_INSET dari tepi.
     */
    public void bar(Ui ui, String frameName, String fillName, float x, float y, float w, float h, float fraction) {
        image(ui, frameName, x, y, w, h);
        float f = Math.max(0f, Math.min(1f, fraction));
        if (f <= 0f) return;
        float ix = UiLayout.BAR_INSET;
        float fw = (w - 2 * ix) * f;
        float fh = h - 2 * ix;
        Texture t = get(fillName);
        if (t != null) {
            region.setTexture(t);
            region.setRegion(0, 0, Math.max(1, Math.round(t.getWidth() * f)), t.getHeight());
            ui.batch.draw(region, x + ix, y + ix, fw, fh);
        } else {
            report(fillName, w - 2 * ix, fh);
            if (SHOW_PLACEHOLDERS) ui.rect(x + ix, y + ix, fw, fh, PH_FILL);
        }
    }

    @Override
    public void dispose() {
        for (Texture t : cache.values()) t.dispose();
        cache.clear();
    }
}
