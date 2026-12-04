package com.finpro.frontend.demo;

import com.finpro.frontend.command.Command;
import com.finpro.frontend.command.PassCommand;
import com.finpro.frontend.command.ShootCommand;
import com.finpro.frontend.command.TrainCommand;
import com.finpro.frontend.event.EventBus;
import com.finpro.frontend.match.Match;
import com.finpro.frontend.match.MatchStrategy;
import com.finpro.frontend.match.Tactic;
import com.finpro.frontend.match.TurnResult;
import com.finpro.frontend.match.TurnType;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import com.finpro.frontend.tournament.TieOutcome;
import com.finpro.frontend.tournament.Tournament;
import java.util.Random;

/** Alat balancing: simulasikan ribuan karier dengan gaya main berbeda. Jalankan main() dari IDE. */
public class BalanceSim {
    enum Style { SHOOT_ONLY, PASS_SHOOT, SKIP_ALWAYS, TRAINED_PASS_SHOOT }

    public static void main(String[] args) {
        int runs = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        for (Style s : Style.values()) {
            double[] r = simulate(s, runs, new Random(42));
            System.out.printf("%-20s juara %5.1f%% | lolos QF %5.1f%% | lolos SF %5.1f%% | rata-rata gol/match %.2f%n",
                    s, r[0] * 100, r[1] * 100, r[2] * 100, r[3]);
        }
    }

    public static double[] simulate(Style style, int runs, Random rnd) {
        int champ = 0, qf = 0, sf = 0, matches = 0, goals = 0;
        for (int i = 0; i < runs; i++) {
            Career c = new Career(new Player("Sim"));
            EventBus bus = new EventBus();
            Tournament t = new Tournament(c, bus, rnd);
            while (!t.isOver()) {
                int idx = t.currentIndex();
                if (style == Style.TRAINED_PASS_SHOOT) { // latih 1x sebelum match (energi -20, +2 stat)
                    new TrainCommand(c, idx % 2 == 0 ? Stat.SHOOTING : Stat.PASSING).execute();
                }
                Match m = t.createMatch(Tactic.BALANCED);
                int before = c.getMatchStats().getGoals();
                play(m, c, rnd, style);
                goals += c.getMatchStats().getGoals() - before;
                matches++;
                TieOutcome o = t.finishMatch(idx, m.getHome().getGoals(), m.getAway().getGoals());
                if (o.type() == TieOutcome.Type.ADVANCED && idx == 1) qf++;
                if (o.type() == TieOutcome.Type.ADVANCED && idx == 3) sf++;
                if (o.type() == TieOutcome.Type.CHAMPION) champ++;
            }
        }
        return new double[]{champ / (double) runs, qf / (double) runs, sf / (double) runs, goals / (double) matches};
    }

    private static void play(Match m, Career c, Random rnd, Style style) {
        int guard = 0;
        while (!m.isFinished() && guard++ < 500) {
            TurnResult tr = m.nextTurn();
            if (tr.type() != TurnType.PLAYER_CHANCE) continue;
            switch (style) {
                case SKIP_ALWAYS -> m.skipChance();
                case SHOOT_ONLY -> shootOrSkip(m, c, rnd);
                default -> {
                    if (c.getPlayer().getEnergy() >= 15) {
                        m.playerAct(new PassCommand(c, rnd));
                    }
                    shootOrSkip(m, c, rnd);
                }
            }
        }
    }

    private static void shootOrSkip(Match m, Career c, Random rnd) {
        Command shoot = new ShootCommand(c, rnd);
        if (!shoot.canExecute() || !m.playerAct(shoot).success()) {
            m.skipChance();
        }
    }
}
