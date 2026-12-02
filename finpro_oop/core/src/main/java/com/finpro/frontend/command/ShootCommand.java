package com.finpro.frontend.command;

import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.MatchStats;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.util.Random;

public class ShootCommand implements Command {
    static final int ENERGY_COST = 10;
    /** Bonus peluang gol kalau tembakan didahului umpan yang berhasil di peluang yang sama. */
    static final int PASS_BONUS = 10;
    /** Peluang dasar gol = stat SHOOTING x SHOT_FACTOR (stat 50 jadi 33%). */
    static final double SHOT_FACTOR = 0.65;
    static final int MAX_CHANCE = 95;

    private final Career career;
    private final Random random;
    /** Bonus tambahan (misal dari dribel yang lolos). */
    private final int bonus;

    private int appliedEnergy;
    private int goalAdded;
    private int assistAdded;
    private boolean previousPending;

    public ShootCommand(Career career, Random random) {
        this(career, random, 0);
    }

    public ShootCommand(Career career, Random random, int bonus) {
        this.career = career;
        this.random = random;
        this.bonus = bonus;
    }

    @Override
    public String getName() { return "Tembak"; }

    @Override
    public boolean canExecute() {
        return career.getPlayer().getEnergy() >= ENERGY_COST;
    }

    public boolean scored() { return goalAdded == 1; }

    @Override
    public String execute() {
        Player p = career.getPlayer();
        MatchStats ms = career.getMatchStats();

        appliedEnergy = p.changeEnergy(-ENERGY_COST);
        previousPending = ms.isPendingPass();

        int chance = Math.min(MAX_CHANCE,
                (int) Math.round(p.getStat(Stat.SHOOTING) * SHOT_FACTOR)
                        + (previousPending ? PASS_BONUS : 0) + bonus);
        boolean goal = random.nextInt(100) < chance;
        goalAdded = goal ? 1 : 0;
        assistAdded = (goal && previousPending) ? 1 : 0;

        ms.addGoals(goalAdded);
        ms.addAssists(assistAdded);
        ms.setPendingPass(false);

        return goal ? "GOL!" : "Tembakan melenceng.";
    }

    @Override
    public void undo() {
        MatchStats ms = career.getMatchStats();
        career.getPlayer().changeEnergy(-appliedEnergy);
        ms.addGoals(-goalAdded);
        ms.addAssists(-assistAdded);
        ms.setPendingPass(previousPending);
    }
}