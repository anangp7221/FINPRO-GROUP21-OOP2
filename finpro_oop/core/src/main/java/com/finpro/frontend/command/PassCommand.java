package com.finpro.frontend.command;

import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.MatchStats;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.util.Random;

public class PassCommand implements Command {
    static final int ENERGY_COST = 5;
    /** Bonus dasar peluang umpan (biar stat awal 50 gak terlalu sulit). */
    public static final int EASE = 20;
    public static final int MAX_CHANCE = 95;

    private final Career career;
    private final Random random;
    /** Pengurang peluang sukses (risiko umpan terpotong lawan). */
    private final int penalty;

    private int appliedEnergy;
    private int passAdded;
    private boolean previousPending;

    public PassCommand(Career career, Random random) {
        this(career, random, 0);
    }

    public PassCommand(Career career, Random random, int penalty) {
        this.career = career;
        this.random = random;
        this.penalty = penalty;
    }

    @Override
    public String getName() { return "Umpan"; }

    @Override
    public boolean canExecute() {
        return career.getPlayer().getEnergy() >= ENERGY_COST;
    }

    public boolean succeeded() { return passAdded == 1; }

    @Override
    public String execute() {
        Player p = career.getPlayer();
        MatchStats ms = career.getMatchStats();

        appliedEnergy = p.changeEnergy(-ENERGY_COST);
        previousPending = ms.isPendingPass();

        int chance = Math.min(MAX_CHANCE, p.getStat(Stat.PASSING) + EASE - penalty);
        boolean success = random.nextInt(100) < chance;
        passAdded = success ? 1 : 0;
        ms.addPasses(passAdded);
        ms.setPendingPass(success);

        return success ? "Umpan berhasil!" : "Umpan terpotong lawan.";
    }

    @Override
    public void undo() {
        MatchStats ms = career.getMatchStats();
        career.getPlayer().changeEnergy(-appliedEnergy);
        ms.addPasses(-passAdded);
        ms.setPendingPass(previousPending);
    }
}