package com.finpro.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.finpro.frontend.app.GameSession;
import com.finpro.frontend.engine.CareerClock;
import com.finpro.frontend.engine.GameLoop;
import com.finpro.frontend.net.BackendClient;
import com.finpro.frontend.screen.CareerScreen;
import com.finpro.frontend.screen.EndScreen;
import com.finpro.frontend.screen.LeaderboardScreen;
import com.finpro.frontend.screen.LoginScreen;
import com.finpro.frontend.screen.MatchScreen;
import com.finpro.frontend.screen.MenuScreen;
import com.finpro.frontend.screen.ResultScreen;
import com.finpro.frontend.screen.StoryScreen;
import com.finpro.frontend.ui.Art;
import com.finpro.frontend.ui.Ui;

/**
 * Titik masuk game (libGDX). Mengatur perpindahan layar:
 * Menu -> Karier -> Match -> Hasil -> (Cerita) -> Karier ... -> Ending.
 */
public class Main extends Game {
    private Ui ui;
    private Art art;
    private GameSession session;
    private GameLoop clock;
    private BackendClient backend;

    @Override
    public void create() {
        ui = new Ui();
        art = new Art();
        session = new GameSession();
        clock = new GameLoop(new CareerClock());
        backend = new BackendClient();
        showLogin();
    }

    @Override
    public void render() {
        clock.update(Gdx.graphics.getDeltaTime()); // Game Loop: waktu main karier bertambah tiap frame
        super.render();
    }

    @Override
    public void resize(int width, int height) {
        ui.resize(width, height);
        super.resize(width, height);
    }

    @Override
    public void dispose() {
        Screen current = getScreen();
        if (current != null) current.dispose();
        ui.dispose();
        art.dispose();
    }

    public Ui getUi() { return ui; }
    public Art getArt() { return art; }
    public GameSession getSession() { return session; }
    public BackendClient getBackend() { return backend; }

    // ---------- navigasi ----------

    public void showMenu() { setScreen(new MenuScreen(this)); }

    public void showLogin() { setScreen(new LoginScreen(this)); }

    public void showLeaderboard() { setScreen(new LeaderboardScreen(this)); }

    /** Layar karier. Kalau turnamen sudah selesai ke ending; kalau ada scene pembuka tampilkan dulu. */
    public void showCareer() {
        if (session.getTournament().isOver()) {
            showEnd();
            return;
        }
        if (session.announceRoundIfNeeded()) {
            showStory(this::showCareer);
            return;
        }
        setScreen(new CareerScreen(this));
    }

    public void startMatch() {
        session.startMatch();
        showMatch();
    }

    /** Layar match untuk match yang sedang berjalan (juga dipakai setelah scene cerita di tengah match). */
    public void showMatch() { setScreen(new MatchScreen(this, session.getMatch())); }

    public void showStory(Runnable onDone) { setScreen(new StoryScreen(this, onDone)); }

    /** Dipanggil saat peluit akhir: hitung hasil tie lalu tampilkan. */
    public void afterMatch() {
        session.finishMatch();
        setScreen(new ResultScreen(this));
    }

    /** Setelah layar hasil: tampilkan scene cerita yang terpicu (bila ada), lalu lanjut. */
    public void afterResult() {
        if (session.getStory().hasActiveScene()) {
            showStory(this::afterStory);
        } else {
            afterStory();
        }
    }

    private void afterStory() {
        if (session.getTournament().isOver()) {
            showEnd();
        } else {
            showCareer();
        }
    }

    public void showEnd() { setScreen(new EndScreen(this)); }
}
