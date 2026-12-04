package com.finpro.frontend.match;

public interface MatchStrategy {
    String getName();

    int attackWeight();

    int scoreChance();

    int defenseRating();
}
