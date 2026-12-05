package com.finpro.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.finpro.frontend.app.GameSession;
import com.finpro.frontend.audio.Audio;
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

public class Main extends Game {
    private Ui ui;
    private Art art;
    private Audio audio;
    private GameSession session;
    private GameLoop clock;
    private BackendClient backend;

    @Override
    public void create() {
        ui = new Ui();
        art = new Art();
        audio = new Audio();
        session = new GameSession();
        clock = new GameLoop(new CareerClock());
        backend = new BackendClient();
        showLogin();
    }

    @Override
    public void render() {
        clock.update(Gdx.graphics.getDeltaTime());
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
        audio.dispose();
    }

    @Override
    public void setScreen(Screen screen) {
        super.setScreen(screen);
        if (screen instanceof StoryScreen) return;
        audio.playMusic(screen instanceof MatchScreen ? Audio.MUSIC_MATCH : Audio.MUSIC_MENU);
    }

    public Ui getUi() { return ui; }
    public Art getArt() { return art; }
    public Audio getAudio() { return audio; }
    public GameSession getSession() { return session; }
    public BackendClient getBackend() { return backend; }


    public void showMenu() { setScreen(new MenuScreen(this)); }

    public void showLogin() { setScreen(new LoginScreen(this)); }

    public void showLeaderboard() { setScreen(new LeaderboardScreen(this)); }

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

    public void showMatch() { setScreen(new MatchScreen(this, session.getMatch())); }

    public void showStory(Runnable onDone) { setScreen(new StoryScreen(this, onDone)); }

    public void afterMatch() {
        session.finishMatch();
        setScreen(new ResultScreen(this));
    }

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