package com.finpro.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.MenuLayout;

public class MenuScreen extends BaseScreen {
    private static final int MAX_NAME = 14;

    private final StringBuilder name = new StringBuilder();
    private final UiButton continueButton;
    private float time;

    public MenuScreen(Main app) {
        super(app);
        add(new UiButton("MULAI KARIER BARU", UiLayout.BTN_MEDIUM, "menu_new", MenuLayout.BTN_NEW, this::startNew));
        continueButton = add(new UiButton("LANJUTKAN", UiLayout.BTN_MEDIUM, "menu_continue", MenuLayout.BTN_CONTINUE, this::loadGame));
        add(new UiButton("KELUAR", UiLayout.BTN_MEDIUM, "menu_quit", MenuLayout.BTN_QUIT, () -> Gdx.app.exit()));
        add(new UiButton("AKUN", UiLayout.BTN_SMALL, MenuLayout.BTN_ACCOUNT, app::showLogin));
        add(new UiButton("LEADERBOARD", UiLayout.BTN_SMALL, MenuLayout.BTN_BOARD, app::showLeaderboard));
        continueButton.enabled = session.hasSave();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char c) {
                if (c >= 32 && c != 127 && name.length() < MAX_NAME) {
                    name.append(c);
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACKSPACE && name.length() > 0) {
                    name.deleteCharAt(name.length() - 1);
                    return true;
                }
                if (keycode == Input.Keys.ENTER) {
                    startNew();
                    return true;
                }
                return false;
            }
        });
    }

    private void startNew() {
        session.startNewCareer(name.toString());
        app.showCareer();
    }

    private void loadGame() {
        CommandResult r = session.loadCareer();
        if (r.success()) {
            app.showCareer();
        } else {
            status = r.message();
            continueButton.enabled = session.hasSave();
        }
    }

    @Override
    protected void update(float dt) { time += dt; }

    @Override
    protected void draw() {
        art.background(ui, "bg_menu");
        art.image(ui, "logo", MenuLayout.LOGO);
        String account = app.getBackend().isLoggedIn() ? "Login: " + app.getBackend().getUsername() : "Belum login";
        ui.text(ui.small, account, MenuLayout.ACCOUNT_TEXT_X, MenuLayout.ACCOUNT_TEXT_Y, Ui.GRAY);

        ui.text(ui.small, "Nama pemain", MenuLayout.NAME_LABEL_X, MenuLayout.NAME_LABEL_Y, Ui.GRAY);
        art.image(ui, MenuLayout.NAME_FIELD_IMG, MenuLayout.NAME_FIELD);
        boolean cursor = ((int) (time * 2)) % 2 == 0;
        String shown = name.toString();
        if (shown.isEmpty()) {
            ui.text(ui.font, "ketik namamu...", MenuLayout.NAME_TEXT_X, MenuLayout.NAME_TEXT_Y, new Color(0.65f, 0.68f, 0.76f, 1f));
        } else {
            ui.text(ui.font, shown + (cursor ? "|" : ""), MenuLayout.NAME_TEXT_X, MenuLayout.NAME_TEXT_Y, Color.WHITE);
        }
        if (!status.isEmpty()) {
            ui.textCentered(ui.small, status, 0, 60, Ui.W, Ui.RED);
        }
        ui.textCentered(ui.small, "Format: 2 leg perempat final, 2 leg semi final, 1 final", 0, 30, Ui.W, Ui.GRAY);
    }
}
