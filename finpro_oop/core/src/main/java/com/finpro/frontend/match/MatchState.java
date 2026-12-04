package com.finpro.frontend.match;

public interface MatchState {
    String getName();

    TurnResult onTurn(Match match);

    default void onEnter(Match match) { }

    default void onTurnClosed(Match match) { }

    default boolean isFinished() { return false; }
}
