package com.finpro.frontend.screen;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.CareerRecord;
import com.finpro.frontend.model.Stat;
import com.finpro.frontend.net.BackendClient;
import com.finpro.frontend.tournament.Round;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.EndLayout;

/** Akhir karier: juara atau tersingkir, lengkap dengan ringkasan statistik. */
public class EndScreen extends BaseScreen {
    private final boolean champion;
    private final String title;
    private final String ending;
    private final String playerName;
    private String scoreStatus = "";
    private boolean scoreOk;

    public EndScreen(Main app) {
        super(app);
        Career career = session.getCareer();
        playerName = career.getPlayer().getName();
        champion = session.getTournament().isChampion();
        if (champion) {
            title = "JUARA LIGA CHAMPIONS!";
            ending = playerName + " mengangkat trofi Liga Champions bersama Garuda FC. Dari perempat final sampai final, "
                    + "namamu akan dikenang sebagai bagian dari malam bersejarah itu.";
        } else {
            Round r = session.getTournament().roundAt(session.getLastRoundIndex());
            title = "TERSINGKIR DI " + r.stageName().toUpperCase();
            ending = switch (r.stage()) {
                case 0 -> "Perjalanan berhenti terlalu cepat. Tapi pengalaman di panggung Eropa ini akan jadi bekalmu di musim depan.";
                case 1 -> "Tinggal selangkah lagi menuju final. " + playerName + " pulang dengan kepala tegak dan tekad yang lebih besar.";
                default -> "Kalah di final memang menyakitkan. Tapi kamu sudah sampai sejauh ini, dan kesempatan kedua masih terbuka.";
            };
        }
        add(new UiButton("MAIN LAGI", UiLayout.BTN_MEDIUM, "end_again", EndLayout.AGAIN, () -> {
            session.startNewCareer(playerName);
            app.showCareer();
        }));
        add(new UiButton("MENU UTAMA", UiLayout.BTN_MEDIUM, "end_menu", EndLayout.MENU, app::showMenu));
        submitScore();
    }

    private void submitScore() {
        BackendClient backend = app.getBackend();
        if (!backend.isLoggedIn()) {
            scoreStatus = "Belum login, score tidak dikirim ke leaderboard";
            scoreOk = false;
            return;
        }
        CareerRecord record = session.getCareer().getRecord();
        scoreStatus = "Mengirim score...";
        scoreOk = true;
        backend.submitScore(playerName, record.getGoals(), record.getAssists(), (ok, message) -> {
            scoreStatus = message;
            scoreOk = ok;
        });
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_menu");
        Career career = session.getCareer();
        CareerRecord r = career.getRecord();
        art.image(ui, UiLayout.PANEL_BIG, EndLayout.PANEL);
        ui.textCentered(ui.big, title, 190, 625, 900, champion ? Ui.GOLD : Ui.RED);
        ui.textWrapped(ui.font, ending, 230, 545, 820, Color.WHITE);

        ui.text(ui.font, "RINGKASAN KARIER", 230, 430, Ui.GOLD);
        ui.text(ui.font, "Pertandingan : " + r.getMatches(), 230, 395, Color.WHITE);
        ui.text(ui.font, "Menang / Seri / Kalah : " + r.getWins() + " / " + r.getDraws() + " / " + r.getLosses(), 230, 360, Color.WHITE);
        ui.text(ui.font, "Gol : " + r.getGoals() + "     Assist : " + r.getAssists(), 230, 325, Color.WHITE);
        ui.text(ui.font, "Passing " + career.getPlayer().getStat(Stat.PASSING) + "  |  Shooting "
                + career.getPlayer().getStat(Stat.SHOOTING) + "  |  Stamina " + career.getPlayer().getStat(Stat.STAMINA), 230, 290, Color.WHITE);
        int minutes = (int) (career.getPlayTimeSeconds() / 60);
        ui.text(ui.small, "Waktu bermain: " + minutes + " menit", 230, 250, Ui.GRAY);
        ui.text(ui.small, scoreStatus, 230, 215, scoreOk ? Ui.GREEN : Ui.RED);
    }
}
