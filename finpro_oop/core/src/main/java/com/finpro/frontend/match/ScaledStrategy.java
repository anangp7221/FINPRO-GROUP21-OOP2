package com.finpro.frontend.match;

/**
 * Strategi lawan yang lebih kuat/lemah dari Tactic dasarnya.
 * Contoh Strategy pattern dengan class sendiri (bukan enum): tinggal implement MatchStrategy.
 */
public class ScaledStrategy implements MatchStrategy {
    private final Tactic base;
    private final int scoreBonus;
    private final int defenseBonus;

    public ScaledStrategy(Tactic base, int scoreBonus, int defenseBonus) {
        this.base = base;
        this.scoreBonus = scoreBonus;
        this.defenseBonus = defenseBonus;
    }

    @Override public String getName() { return base.getName(); }
    @Override public int attackWeight() { return base.attackWeight(); }
    @Override public int scoreChance() { return base.scoreChance() + scoreBonus; }
    @Override public int defenseRating() { return base.defenseRating() + defenseBonus; }
}
