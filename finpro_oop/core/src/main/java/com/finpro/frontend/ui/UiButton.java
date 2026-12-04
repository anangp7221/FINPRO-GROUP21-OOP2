package com.finpro.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;

/**
 * Tombol bergambar. Gambar dicari berurutan:
 *  1. Gambar khusus tombol ini (opsional): ui/btn_<id>_normal (+ _hover, _disabled, _selected).
 *     Kalau ada, teks dianggap sudah ada di gambar, jadi kode tidak menulis label.
 *  2. Gambar skin umum: <skin>_normal (+ _hover, _disabled, _selected), label ditulis kode di tengahnya.
 * Kalau _hover/_disabled/_selected tidak ada, dipakai _normal dengan warna digelapkan/dicerahkan.
 * Klik ditangani BaseScreen; kotak klik = x,y,w,h.
 */
public class UiButton {
    private static final Color DIM = new Color(0.45f, 0.45f, 0.45f, 1f);
    private static final Color HOVER = new Color(1.18f, 1.18f, 1.18f, 1f);
    private static final Color SELECTED = new Color(1.15f, 1.0f, 0.65f, 1f);
    private static final Color TEXT_ON = new Color(1f, 1f, 1f, 1f);
    private static final Color TEXT_OFF = new Color(0.60f, 0.62f, 0.68f, 1f);

    private String label;
    private final String skin;
    private final String id;
    public final float x, y, w, h;
    public boolean enabled = true;
    public boolean visible = true;
    public boolean selected = false;
    private final Runnable action;

    /** id boleh null (tombol itu tidak punya gambar khusus). */
    public UiButton(String label, String skin, String id, UiLayout.R r, Runnable action) {
        this.label = label;
        this.skin = skin;
        this.id = id;
        this.x = r.x();
        this.y = r.y();
        this.w = r.w();
        this.h = r.h();
        this.action = action;
    }

    public UiButton(String label, String skin, UiLayout.R r, Runnable action) {
        this(label, skin, null, r, action);
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public boolean contains(Vector2 p) {
        return p.x >= x && p.x <= x + w && p.y >= y && p.y <= y + h;
    }

    public void click() {
        if (enabled && visible && action != null) action.run();
    }

    public void draw(Ui ui, Art art, Vector2 mouse) {
        if (!visible) return;
        boolean hover = enabled && contains(mouse);

        boolean custom = id != null && art.has("ui/btn_" + id + "_normal");
        String base = custom ? "ui/btn_" + id : skin;
        String suffix = !enabled ? "_disabled" : selected ? "_selected" : hover ? "_hover" : "_normal";

        Texture t = art.get(base + suffix);
        Color tint = Color.WHITE;
        if (t == null) {
            t = art.get(base + "_normal");
            if (!enabled) tint = DIM;
            else if (selected) tint = SELECTED;
            else if (hover) tint = HOVER;
        }

        if (t != null) {
            ui.batch.setColor(tint);
            ui.batch.draw(t, x, y, w, h);
            ui.batch.setColor(Color.WHITE);
        } else {
            Color c = !enabled ? DIM : selected ? Ui.GOLD : hover ? Color.WHITE : new Color(1f, 0.25f, 0.85f, 1f);
            art.placeholder(ui, base + "_normal", x, y, w, h, c);
        }

        if (!custom && label != null && !label.isEmpty()) {
            ui.textCentered(ui.font, label, x, y + h / 2f + ui.capHeight(ui.font) / 2f, w, enabled ? TEXT_ON : TEXT_OFF);
        }
    }
}
