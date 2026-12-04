package com.finpro.frontend.screen;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.net.BackendClient.ScoreEntry;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.LeaderboardLayout;
import java.util.List;

public class LeaderboardScreen extends BaseScreen {
    private static final int LIMIT = 10;
    private static final int MAX_CHARS = 14;

    private List<ScoreEntry> entries = List.of();
    private boolean loading = true;

    public LeaderboardScreen(Main app) {
        super(app);
        add(new UiButton("KEMBALI", UiLayout.BTN_LARGE, LeaderboardLayout.BACK, app::showMenu));
        app.getBackend().leaderboard(LIMIT, (ok, message, list) -> {
            loading = false;
            if (ok) {
                entries = list;
            } else {
                status = message;
            }
        });
    }

    private static String clip(String s) {
        return s.length() > MAX_CHARS ? s.substring(0, MAX_CHARS) : s;
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_menu");
        art.image(ui, UiLayout.PANEL_BIG, LeaderboardLayout.PANEL);
        ui.textCentered(ui.big, "LEADERBOARD", LeaderboardLayout.PANEL.x(), LeaderboardLayout.TITLE_Y,
                LeaderboardLayout.PANEL.w(), Ui.GOLD);

        float hy = LeaderboardLayout.HEADER_Y;
        ui.text(ui.small, "#", LeaderboardLayout.COL_RANK, hy, Ui.GRAY);
        ui.text(ui.small, "PEMAIN", LeaderboardLayout.COL_PLAYER, hy, Ui.GRAY);
        ui.text(ui.small, "AKUN", LeaderboardLayout.COL_USER, hy, Ui.GRAY);
        ui.text(ui.small, "GOL", LeaderboardLayout.COL_GOAL, hy, Ui.GRAY);
        ui.text(ui.small, "ASSIST", LeaderboardLayout.COL_ASSIST, hy, Ui.GRAY);

        float cx = LeaderboardLayout.PANEL.x();
        float cw = LeaderboardLayout.PANEL.w();
        if (loading) {
            ui.textCentered(ui.font, "Memuat...", cx, 400, cw, Color.WHITE);
            return;
        }
        if (!status.isEmpty()) {
            ui.textCentered(ui.font, status, cx, 400, cw, Ui.RED);
            return;
        }
        if (entries.isEmpty()) {
            ui.textCentered(ui.font, "Belum ada score", cx, 400, cw, Color.WHITE);
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            float y = LeaderboardLayout.ROW_Y - i * LeaderboardLayout.ROW_GAP;
            Color c = i == 0 ? Ui.GOLD : Color.WHITE;
            ui.text(ui.font, String.valueOf(i + 1), LeaderboardLayout.COL_RANK, y, c);
            ui.text(ui.font, clip(e.playerName()), LeaderboardLayout.COL_PLAYER, y, c);
            ui.text(ui.font, clip(e.username()), LeaderboardLayout.COL_USER, y, c);
            ui.text(ui.font, String.valueOf(e.goals()), LeaderboardLayout.COL_GOAL, y, c);
            ui.text(ui.font, String.valueOf(e.assists()), LeaderboardLayout.COL_ASSIST, y, c);
        }
    }
}
