package com.finpro.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.finpro.frontend.app.GameSession;
import com.finpro.frontend.screen.MenuScreen;
import com.finpro.frontend.ui.Art;
import com.finpro.frontend.ui.Ui;

/** Entry point aplikasi libGDX yang mengelola resource UI, art, sesi, dan navigasi layar. */
public class Main extends Game {
    private Ui ui;
    private Art art;
    private GameSession session;

    @Override
    public void create() {
        ui = new Ui();
        art = new Art();
        session = new GameSession();
        showMenu();
    }

    public Ui getUi() {
        return ui;
    }

    public Art getArt() {
        return art;
    }

    public GameSession getSession() {
        return session;
    }

    public void showMenu() {
        switchScreen(new MenuScreen(this));
    }

    public void showCareer() {
        // Aktifkan baris di bawah setelah CareerScreen dibuat:
        // switchScreen(new CareerScreen(this));
    }

    public void switchScreen(Screen next) {
        Screen previous = getScreen();
        setScreen(next);
        if (previous != null && previous != next) {
            previous.dispose();
        }
    }

    @Override
    public void dispose() {
        Screen current = getScreen();
        setScreen(null);
        if (current != null) {
            current.dispose();
        }
        if (art != null) {
            art.dispose();
            art = null;
        }
        if (ui != null) {
            ui.dispose();
            ui = null;
        }
    }
}