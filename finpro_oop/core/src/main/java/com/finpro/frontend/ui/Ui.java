package com.finpro.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Pembantu gambar tingkat rendah: satu SpriteBatch, viewport 1280x720, font, dan fungsi teks.
 * Panel, tombol, dan bar TIDAK digambar dari sini lagi. Semuanya gambar buatanmu (lihat Art + UiLayout).
 * Koordinat virtual 1280x720, titik (0,0) di kiri bawah. Untuk teks, y = tepi ATAS teks.
 *
 * Font: taruh file BitmapFont (.fnt + .png, bisa dibuat dengan Hiero) di assets/fonts/ dengan nama
 * font.fnt (teks biasa), big.fnt (judul), small.fnt (teks kecil). Kalau tidak ada, dipakai font bawaan libGDX.
 */
public class Ui implements Disposable {
    public static final float W = 1280f;
    public static final float H = 720f;

    /** true kalau font buatanmu pixel art (supaya tidak blur). */
    public static final boolean PIXEL_FONT = true;

    /** Warna layar kosong sebelum gambar dipasang. */
    public static final Color BG = new Color(0f, 0f, 0f, 1f);
    // Warna TEKS (bukan warna kotak).
    public static final Color GREEN = new Color(0.20f, 0.72f, 0.40f, 1f);
    public static final Color GOLD = new Color(0.98f, 0.80f, 0.25f, 1f);
    public static final Color RED = new Color(0.88f, 0.28f, 0.28f, 1f);
    public static final Color GRAY = new Color(0.62f, 0.66f, 0.74f, 1f);

    public final SpriteBatch batch = new SpriteBatch();
    public final FitViewport viewport = new FitViewport(W, H);
    public final BitmapFont font = makeFont("font", 1.35f);
    public final BitmapFont big = makeFont("big", 2.5f);
    public final BitmapFont small = makeFont("small", 1.1f);
    public final Texture pixel;
    public final Texture discTex = circleTex(false);
    public final Texture ringTex = circleTex(true);

    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 mouse = new Vector2();

    public Ui() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
    }

    private static BitmapFont makeFont(String file, float fallbackScale) {
        FileHandle fh = Gdx.files.internal("fonts/" + file + ".fnt");
        BitmapFont f;
        boolean custom = fh.exists();
        if (custom) {
            f = new BitmapFont(fh);
        } else {
            f = new BitmapFont();
            f.getData().setScale(fallbackScale);
        }
        Texture.TextureFilter filter = (custom && PIXEL_FONT) ? Texture.TextureFilter.Nearest : Texture.TextureFilter.Linear;
        f.getRegion().getTexture().setFilter(filter, filter);
        return f;
    }

    private static Texture circleTex(boolean ring) {
        int s = 64;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        if (ring) {
            for (int r = 29; r <= 31; r++) pm.drawCircle(s / 2, s / 2, r);
        } else {
            pm.fillCircle(s / 2, s / 2, 31);
        }
        Texture t = new Texture(pm);
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    public void resize(int width, int height) { viewport.update(width, height, true); }

    public void begin() {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
    }

    public void end() { batch.end(); }

    /** Posisi mouse/sentuhan dalam koordinat virtual. */
    public Vector2 mouse() {
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        return viewport.unproject(mouse);
    }

    // ---------- bentuk dasar ----------

    public void rect(float x, float y, float w, float h, Color c) {
        batch.setColor(c);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    public void outline(float x, float y, float w, float h, Color c, float t) {
        rect(x, y, w, t, c);
        rect(x, y + h - t, w, t, c);
        rect(x, y, t, h, c);
        rect(x + w - t, y, t, h, c);
    }

    /** Lingkaran penuh berpusat di (cx, cy). */
    public void dot(float cx, float cy, float r, Color c) {
        batch.setColor(c);
        batch.draw(discTex, cx - r, cy - r, 2 * r, 2 * r);
        batch.setColor(Color.WHITE);
    }

    /** Cincin (lingkaran kosong) berpusat di (cx, cy). */
    public void ring(float cx, float cy, float r, Color c) {
        batch.setColor(c);
        batch.draw(ringTex, cx - r, cy - r, 2 * r, 2 * r);
        batch.setColor(Color.WHITE);
    }

    /** Garis dari (x1,y1) ke (x2,y2) dengan ketebalan t. */
    public void line(float x1, float y1, float x2, float y2, float t, Color c) {
        float dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        batch.setColor(c);
        batch.draw(pixel, x1, y1 - t / 2f, 0, t / 2f, len, t, 1, 1,
                MathUtils.atan2(dy, dx) * MathUtils.radDeg, 0, 0, 1, 1, false, false);
        batch.setColor(Color.WHITE);
    }

    // ---------- teks ----------

    public float capHeight(BitmapFont f) {
        layout.setText(f, "A");
        return layout.height;
    }

    public void text(BitmapFont f, String s, float x, float y, Color c) {
        f.setColor(c);
        f.draw(batch, s, x, y);
    }

    public void textCentered(BitmapFont f, String s, float x, float y, float width, Color c) {
        layout.setText(f, s);
        f.setColor(c);
        f.draw(batch, s, x + (width - layout.width) / 2f, y);
    }

    /** Teks dengan pembungkus baris. Mengembalikan tinggi teks yang terpakai. */
    public float textWrapped(BitmapFont f, String s, float x, float y, float width, Color c) {
        f.setColor(Color.WHITE);
        layout.setText(f, s, c, width, Align.left, true);
        f.draw(batch, layout, x, y);
        return layout.height;
    }

    /** Tinggi teks yang akan terpakai oleh textWrapped, tanpa menggambar. */
    public float measureWrapped(BitmapFont f, String s, float width) {
        layout.setText(f, s, Color.WHITE, width, Align.left, true);
        return layout.height;
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        big.dispose();
        small.dispose();
        pixel.dispose();
        discTex.dispose();
        ringTex.dispose();
    }
}