package com.finpro.frontend.command;

import com.finpro.frontend.match.Match;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.util.Random;

public class DribbleCommand implements Command {
    static final int ENERGY_COST = 8;
    /** Bonus peluang tembakan kalau dribel lolos. */
    static final int SHOT_BONUS = 10;
    /** Bonus dasar peluang dribel (biar stat awal 50 gak terlalu sulit). */
    static final int EASE = 20;
    static final int MAX_CHANCE = 90;

    private final Career career;
    private final Random random;
    private final Match match;
    private int appliedEnergy;
    private boolean won;

    public DribbleCommand(Career career, Random random, Match match) {
        this.career = career;
        this.random = random;
        this.match = match;
    }

    @Override public String getName() { return "Dribel"; }
    @Override public boolean canExecute() { return career.getPlayer().getEnergy() >= ENERGY_COST; }
    public boolean won() { return won; }

    @Override
    public String execute() {
        Player p = career.getPlayer();
        appliedEnergy = p.changeEnergy(-ENERGY_COST);
        int chance = Math.min(MAX_CHANCE, p.getStat(Stat.DRIBBLING) + EASE);
        won = random.nextInt(100) < chance;
        if (won) match.addShotBonus(SHOT_BONUS);
        return won ? "Dribel lolos!" : "Bola direbut lawan.";
    }


    @Override
    public void undo() {
        career.getPlayer().changeEnergy(-appliedEnergy);
        if (won) match.addShotBonus(-SHOT_BONUS);
    }
}