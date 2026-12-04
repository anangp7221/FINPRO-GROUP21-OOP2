package com.finpro.frontend.screen;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.content.Opponent;
import com.finpro.frontend.match.MatchStrategy;
import com.finpro.frontend.match.Tactic;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.CareerRecord;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import com.finpro.frontend.tournament.Round;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.CareerLayout;

/** Layar antar pertandingan: latihan, pilih taktik, simpan, lalu main. */
public class CareerScreen extends BaseScreen {
    private static final String[] BAR_FILLS = {
        UiLayout.BAR_FILL_PASSING, UiLayout.BAR_FILL_SHOOTING, UiLayout.BAR_FILL_STAMINA
    };

    private final Career career;
    private final Round round;
    private final Opponent opponent;
    private final UiButton[] trainButtons = new UiButton[Stat.values().length];
    private final UiButton undoButton;
    private final UiButton[] tacticButtons = new UiButton[Tactic.values().length];

    public CareerScreen(Main app) {
        super(app);
        career = session.getCareer();
        round = session.getTournament().currentRound();
        opponent = session.getTournament().currentOpponent();

        Stat[] stats = Stat.values();
        for (int i = 0; i < stats.length; i++) {
            final Stat s = stats[i];
            trainButtons[i] = add(new UiButton("", UiLayout.BTN_MEDIUM, CareerLayout.trainButton(i), () -> train(s)));
        }
        undoButton = add(new UiButton("Batalkan latihan", UiLayout.BTN_MEDIUM, "career_undo", CareerLayout.UNDO, this::undoTrain));

        Tactic[] tactics = Tactic.values();
        for (int i = 0; i < tactics.length; i++) {
            final Tactic t = tactics[i];
            tacticButtons[i] = add(new UiButton(t.getName(), UiLayout.BTN_MEDIUM, CareerLayout.tacticButton(i), () -> session.setTactic(t)));
        }

        add(new UiButton("MAIN PERTANDINGAN", UiLayout.BTN_LARGE, "career_play", CareerLayout.PLAY, app::startMatch));
        add(new UiButton("SIMPAN", UiLayout.BTN_SMALL, "career_save", CareerLayout.SAVE, this::save));
        add(new UiButton("MENU UTAMA", UiLayout.BTN_SMALL, "career_menu", CareerLayout.MENU, app::showMenu));
    }

    private void train(Stat s) {
        CommandResult r = session.train(s);
        status = r.message();
    }

    private void undoTrain() { status = session.undoTraining().message(); }

    private void save() { status = session.saveCareer().message(); }

    @Override
    protected void update(float dt) {
        Player p = career.getPlayer();
        Stat[] stats = Stat.values();
        for (int i = 0; i < stats.length; i++) {
            trainButtons[i].setLabel("Latih " + stats[i] + "  (" + p.getStat(stats[i]) + " > " + Math.min(100, p.getStat(stats[i]) + 3) + ")");
            trainButtons[i].enabled = p.getEnergy() >= 20;
        }
        undoButton.enabled = session.canUndoTraining();
        Tactic[] tactics = Tactic.values();
        for (int i = 0; i < tactics.length; i++) {
            tacticButtons[i].selected = session.getTactic() == tactics[i];
        }
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_career");
        Player p = career.getPlayer();

        // header
        art.image(ui, CareerLayout.HEADER_IMG, CareerLayout.HEADER);
        ui.text(ui.big, round.getName(), 60, 678, Ui.GOLD);
        ui.text(ui.font, "vs " + opponent.name() + "  |  " + round.getVenueLabel(), 700, 672, Color.WHITE);
        if (round.leg() == 2) {
            ui.text(ui.font, "Agregat leg 1: " + career.getTieFor() + " - " + career.getTieAgainst(), 700, 642, Ui.GREEN);
        } else {
            ui.text(ui.small, "Pertandingan " + career.getWeek() + " dari 5", 700, 642, Ui.GRAY);
        }

        // pemain
        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_PLAYER);
        ui.text(ui.font, "PEMAIN", 60, 590, Ui.GRAY);
        ui.text(ui.font, p.getName(), 60, 560, Ui.GOLD);
        art.image(ui, "player", CareerLayout.PLAYER_SPRITE);
        Stat[] stats = Stat.values();
        for (int i = 0; i < stats.length; i++) {
            float y = 500 - i * 58;
            ui.text(ui.font, stats[i].name(), 60, y, Color.WHITE);
            ui.text(ui.font, String.valueOf(p.getStat(stats[i])), 260, y, Ui.GOLD);
            art.bar(ui, UiLayout.BAR_FRAME, BAR_FILLS[i % BAR_FILLS.length], 60, y - 38, 200, 16, p.getStat(stats[i]) / 100f);
        }
        float ey = 500 - stats.length * 58;
        ui.text(ui.font, "ENERGI", 60, ey, Color.WHITE);
        ui.text(ui.font, p.getEnergy() + "/" + Player.MAX_ENERGY, 260, ey, Ui.GOLD);
        art.bar(ui, UiLayout.BAR_FRAME, UiLayout.BAR_FILL_ENERGY, 60, ey - 38, 200, 16, p.getEnergy() / (float) Player.MAX_ENERGY);

        // latihan
        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_TRAIN);
        ui.text(ui.font, "LATIHAN", 465, 590, Ui.GRAY);
        ui.textWrapped(ui.small, "Tiap latihan: -20 energi, +3 stat. Energi yang terpakai berkurang saat kick-off.", 465, 568, 350, Ui.GRAY);

        // taktik
        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_TACTIC);
        ui.text(ui.font, "TAKTIK", 870, 590, Ui.GRAY);
        MatchStrategy t = session.getTactic();
        if (t instanceof Tactic tt) {
            ui.textWrapped(ui.small, tacticHint(tt), 875, 335, 340, Ui.GRAY);
        }

        // bawah
        art.image(ui, CareerLayout.INFO_IMG, CareerLayout.INFO);
        ui.text(ui.font, "LAWAN: " + opponent.name(), 60, 215, Ui.GOLD);
        ui.textWrapped(ui.small, opponent.description(), 60, 185, 740, Color.WHITE);
        CareerRecord r = career.getRecord();
        ui.text(ui.font, "Rekor: " + r.getMatches() + " main | " + r.getWins() + "M " + r.getDraws() + "S " + r.getLosses()
                + "K | Gol " + r.getGoals() + " | Assist " + r.getAssists(), 60, 130, Color.WHITE);
        ui.textWrapped(ui.small, status, 60, 90, 740, Ui.GREEN);
    }

    private static String tacticHint(Tactic t) {
        return switch (t) {
            case DEFENSIVE -> "Bertahan: lebih sedikit peluang untukmu, tapi lawan lebih sulit mencetak gol.";
            case BALANCED -> "Seimbang: peluang dan pertahanan sama rata.";
            case ATTACKING -> "Menyerang: lebih banyak peluang untukmu, tapi pertahanan lebih terbuka.";
        };
    }
}
