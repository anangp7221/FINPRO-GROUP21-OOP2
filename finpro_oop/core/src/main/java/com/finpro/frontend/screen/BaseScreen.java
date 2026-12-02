package com.finpro.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.finpro.frontend.Main;
import com.finpro.frontend.app.GameSession;
import com.finpro.frontend.ui.Art;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import java.util.ArrayList;
import java.util.List;

/** Kerangka semua layar: siklus update, gambar, dan klik tombol. */
public abstract class BaseScreen implements Screen {
    protected final Main app;
    protected final Ui ui;
    protected final Art art;
    protected final GameSession session;
    protected final List<UiButton> buttons = new ArrayList<>();
    protected String status = "";

    protected BaseScreen(Main app) {
        this.app = app;
        this.ui = app.getUi();
        this.art = app.getArt();
        this.session = app.getSession();
    }

    protected UiButton add(UiButton b) {
        buttons.add(b);
        return b;
    }

    /** Logika per frame (refresh teks/status tombol). */
    protected void update(float dt) { }

    /** Gambar latar, panel, dan teks (di antara ui.begin() dan ui.end()). */
    protected abstract void draw();

    @Override
    public void render(float delta) {
        update(delta);
        if (Gdx.input.justTouched()) {
            Vector2 p = ui.mouse();
            for (UiButton b : new ArrayList<>(buttons)) {
                if (b.visible && b.enabled && b.contains(p)) {
                    b.click();
                    return; // layar mungkin sudah berganti
                }
            }
        }
        ScreenUtils.clear(Ui.BG.r, Ui.BG.g, Ui.BG.b, 1f);
        ui.begin();
        draw();
        Vector2 mouse = ui.mouse();
        for (UiButton b : buttons) b.draw(ui, art, new Vector2(mouse));
        ui.end();
    }

    @Override public void show() { Gdx.input.setInputProcessor(null); }
    @Override public void resize(int width, int height) { ui.resize(width, height); }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { Gdx.input.setInputProcessor(null); }
    @Override public void dispose() { }
}
