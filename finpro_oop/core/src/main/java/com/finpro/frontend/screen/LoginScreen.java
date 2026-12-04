package com.finpro.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.Main;
import com.finpro.frontend.net.BackendClient;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.LoginLayout;
import com.finpro.frontend.ui.UiLayout.MenuLayout;

public class LoginScreen extends BaseScreen {
    private static final int MAX_USERNAME = 30;
    private static final int MAX_PASSWORD = 72;
    private static final int VISIBLE_CHARS = 18;

    private final StringBuilder username = new StringBuilder();
    private final StringBuilder password = new StringBuilder();
    private final UiButton loginButton;
    private final UiButton registerButton;
    private boolean passwordFocused;
    private boolean busy;
    private boolean statusOk;
    private float time;

    public LoginScreen(Main app) {
        super(app);
        loginButton = add(new UiButton("MASUK", UiLayout.BTN_MEDIUM, LoginLayout.BTN_LOGIN, () -> submit(false)));
        registerButton = add(new UiButton("DAFTAR", UiLayout.BTN_MEDIUM, LoginLayout.BTN_REGISTER, () -> submit(true)));
        add(new UiButton("LEWATI", UiLayout.BTN_MEDIUM, LoginLayout.BTN_SKIP, app::showMenu));
        BackendClient backend = app.getBackend();
        if (backend.isLoggedIn()) {
            setStatus("Sedang masuk sebagai " + backend.getUsername(), true);
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char c) {
                StringBuilder target = passwordFocused ? password : username;
                int max = passwordFocused ? MAX_PASSWORD : MAX_USERNAME;
                if (c >= 32 && c != 127 && target.length() < max) {
                    target.append(c);
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyDown(int keycode) {
                StringBuilder target = passwordFocused ? password : username;
                if (keycode == Input.Keys.BACKSPACE && target.length() > 0) {
                    target.deleteCharAt(target.length() - 1);
                    return true;
                }
                if (keycode == Input.Keys.TAB) {
                    passwordFocused = !passwordFocused;
                    return true;
                }
                if (keycode == Input.Keys.ENTER) {
                    if (passwordFocused) {
                        submit(false);
                    } else {
                        passwordFocused = true;
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void setStatus(String message, boolean ok) {
        status = message;
        statusOk = ok;
    }

    private void submit(boolean register) {
        if (busy) return;
        String user = username.toString().trim();
        if (user.isEmpty() || password.length() == 0) {
            setStatus("Username dan password wajib diisi", false);
            return;
        }
        busy = true;
        setStatus("Menghubungi server...", true);
        BackendClient.Callback callback = (ok, message) -> {
            busy = false;
            setStatus(message, ok);
            if (ok && app.getScreen() == this) {
                app.showMenu();
            }
        };
        if (register) {
            app.getBackend().register(user, password.toString(), callback);
        } else {
            app.getBackend().login(user, password.toString(), callback);
        }
    }

    private static boolean contains(UiLayout.R r, Vector2 p) {
        return p.x >= r.x() && p.x <= r.right() && p.y >= r.y() && p.y <= r.top();
    }

    @Override
    protected void update(float dt) {
        time += dt;
        loginButton.enabled = !busy;
        registerButton.enabled = !busy;
        if (Gdx.input.justTouched()) {
            Vector2 p = ui.mouse();
            if (contains(LoginLayout.USER_FIELD, p)) {
                passwordFocused = false;
            } else if (contains(LoginLayout.PASS_FIELD, p)) {
                passwordFocused = true;
            }
        }
    }

    private void drawField(String label, String value, String placeholder, UiLayout.R field, boolean focused) {
        ui.text(ui.small, label, field.x(), field.top() + 29, Ui.GRAY);
        art.image(ui, MenuLayout.NAME_FIELD_IMG, field);
        if (focused) {
            ui.outline(field.x(), field.y(), field.w(), field.h(), Ui.GOLD, 2);
        }
        float textX = field.x() + 15;
        float textY = field.y() + 38;
        if (value.isEmpty()) {
            ui.text(ui.font, placeholder, textX, textY, new Color(0.65f, 0.68f, 0.76f, 1f));
            return;
        }
        String shown = value.length() > VISIBLE_CHARS ? value.substring(value.length() - VISIBLE_CHARS) : value;
        boolean cursor = focused && ((int) (time * 2)) % 2 == 0;
        ui.text(ui.font, shown + (cursor ? "|" : ""), textX, textY, Color.WHITE);
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_menu");
        ui.textCentered(ui.big, "LOGIN", 0, 640, Ui.W, Ui.GOLD);
        drawField("Username", username.toString(), "ketik username...", LoginLayout.USER_FIELD, !passwordFocused);
        drawField("Password", "*".repeat(password.length()), "ketik password...", LoginLayout.PASS_FIELD, passwordFocused);
        if (!status.isEmpty()) {
            ui.textCentered(ui.small, status, 0, 60, Ui.W, statusOk ? Ui.GREEN : Ui.RED);
        }
        ui.textCentered(ui.small, "TAB pindah kolom, ENTER untuk masuk", 0, 30, Ui.W, Ui.GRAY);
    }
}
