package com.finpro.frontend.screen;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.Main;
import com.finpro.frontend.content.Roster;
import com.finpro.frontend.tournament.Round;
import com.finpro.frontend.tournament.TieOutcome;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.ResultLayout;
import java.util.List;

/** Hasil pertandingan: skor, agregat, adu penalti (bila ada), dan hasil tie. */
public class ResultScreen extends BaseScreen {
    private final TieOutcome outcome;
    private final Round round;
    private final String opponentName;

    public ResultScreen(Main app) {
        super(app);
        this.outcome = session.getLastOutcome();
        this.round = session.getTournament().roundAt(session.getLastRoundIndex());
        this.opponentName = Roster.opponentFor(round.stage()).name();
        add(new UiButton("LANJUT", UiLayout.BTN_LARGE, "result_next", ResultLayout.NEXT, app::afterResult));
    }

    @Override
    protected void draw() {
        art.background(ui, "bg_career");
        art.image(ui, UiLayout.PANEL_BIG, ResultLayout.PANEL);
        ui.textCentered(ui.big, "FULL TIME", 190, 618, 900, Ui.GOLD);
        ui.textCentered(ui.font, round.getName(), 190, 555, 900, Ui.GRAY);
        ui.textCentered(ui.big, Roster.CLUB + "  " + session.getLastHomeGoals() + " - "
                + session.getLastAwayGoals() + "  " + opponentName, 190, 525, 900, Color.WHITE);

        Color c = switch (outcome.type()) {
            case CHAMPION, ADVANCED -> Ui.GREEN;
            case ELIMINATED -> Ui.RED;
            case NEXT_LEG -> Ui.GOLD;
        };
        ui.textWrapped(ui.font, outcome.summary(), 230, 440, 820, c);

        List<String> pens = outcome.penaltyLog();
        if (!pens.isEmpty()) {
            ui.text(ui.font, "ADU PENALTI", 230, 385, Ui.GOLD);
            int shown = Math.min(pens.size(), 18);
            for (int i = 0; i < shown; i++) {
                float x = 230 + (i / 6) * 285;
                float y = 350 - (i % 6) * 27;
                ui.text(ui.small, pens.get(i), x, y, Color.WHITE);
            }
        }
    }
}
