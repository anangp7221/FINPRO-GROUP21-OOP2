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
            trainButtons[i].setLabel("Latih " + stats[i] + " (" + p.getStat(stats[i]) + " > " + Math.min(100, p.getStat(stats[i]) + 3) + ")");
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

        art.image(ui, CareerLayout.HEADER_IMG, CareerLayout.HEADER);
        ui.text(ui.big, round.getName(), 60, 682, Ui.GOLD);
        ui.text(ui.font, "vs " + opponent.name() + "  |  " + round.getVenueLabel(), 700, 682, Color.WHITE);
        if (round.leg() == 2) {
            ui.text(ui.font, "Agregat leg 1: " + career.getTieFor() + " - " + career.getTieAgainst(), 700, 654, Ui.GREEN);
        } else {
            ui.text(ui.small, "Pertandingan " + career.getWeek() + " dari 5", 700, 654, Ui.GRAY);
        }

        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_PLAYER);
        ui.text(ui.font, "PEMAIN", 60, 595, Ui.GRAY);
        ui.text(ui.font, p.getName(), 60, 567, Ui.GOLD);
        art.image(ui, "player", CareerLayout.PLAYER_SPRITE);
        Stat[] stats = Stat.values();
        for (int i = 0; i < stats.length; i++) {
            float y = 515 - i * 48;
            ui.text(ui.small, stats[i].name(), 60, y, Color.WHITE);
            ui.text(ui.small, String.valueOf(p.getStat(stats[i])), 260, y, Ui.GOLD);
            art.bar(ui, UiLayout.BAR_FRAME, BAR_FILLS[i % BAR_FILLS.length], 60, y - 30, 200, 14, p.getStat(stats[i]) / 100f);
        }
        float ey = 515 - stats.length * 48;
        ui.text(ui.small, "ENERGI", 60, ey, Color.WHITE);
        ui.text(ui.small, p.getEnergy() + "/" + Player.MAX_ENERGY, 240, ey, Ui.GOLD);
        art.bar(ui, UiLayout.BAR_FRAME, UiLayout.BAR_FILL_ENERGY, 60, ey - 30, 200, 14, p.getEnergy() / (float) Player.MAX_ENERGY);

        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_TRAIN);
        ui.text(ui.font, "LATIHAN", 465, 595, Ui.GRAY);
        ui.textWrapped(ui.small, "Tiap latihan: -20 energi, +3 stat. Energi berkurang saat kick-off.", 465, 572, 350, Ui.GRAY);

        art.image(ui, CareerLayout.CARD_IMG, CareerLayout.CARD_TACTIC);
        ui.text(ui.font, "TAKTIK", 870, 595, Ui.GRAY);
        MatchStrategy t = session.getTactic();
        if (t instanceof Tactic tt) {
            ui.textWrapped(ui.small, tacticHint(tt), 875, 315, 340, Ui.GRAY);
        }

        art.image(ui, CareerLayout.INFO_IMG, CareerLayout.INFO);
        ui.text(ui.font, "LAWAN: " + opponent.name(), 60, 180, Ui.GOLD);
        ui.textWrapped(ui.small, opponent.description(), 60, 152, 755, Color.WHITE);
        CareerRecord r = career.getRecord();
        ui.text(ui.small, "Rekor: " + r.getMatches() + " main | " + r.getWins() + "M " + r.getDraws() + "S " + r.getLosses()
                + "K | Gol " + r.getGoals() + " | Assist " + r.getAssists(), 60, 96, Color.WHITE);
        ui.textWrapped(ui.small, status, 60, 68, 755, Ui.GREEN);
    }

    private static String tacticHint(Tactic t) {
        return switch (t) {
            case DEFENSIVE -> "Bertahan: lebih sedikit peluang untukmu, tapi lawan lebih sulit mencetak gol.";
            case BALANCED -> "Seimbang: peluang dan pertahanan sama rata.";
            case ATTACKING -> "Menyerang: lebih banyak peluang untukmu, tapi pertahanan lebih terbuka.";
        };
    }
}