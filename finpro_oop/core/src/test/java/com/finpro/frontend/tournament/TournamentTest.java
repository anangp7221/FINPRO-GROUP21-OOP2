package com.finpro.frontend.tournament;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.event.EventBus;
import com.finpro.frontend.event.GameEvent;
import com.finpro.frontend.event.GameEventType;
import com.finpro.frontend.match.Match;
import com.finpro.frontend.match.Tactic;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TournamentTest {
    private Career career;
    private List<GameEvent> events;
    private Tournament tournament;

    @BeforeEach
    void setUp() {
        career = new Career(new Player("Tes"));
        EventBus bus = new EventBus();
        events = new ArrayList<>();
        bus.subscribe(events::add);
        tournament = new Tournament(career, bus, new Random(5));
    }

    private boolean has(GameEventType type, int value) {
        return events.stream().anyMatch(e -> e.type() == type && e.value() == value);
    }

    @Test
    void formatIsFiveMatchesLikeTheChampionsLeague() {
        assertEquals(5, Tournament.TOTAL_MATCHES);
        assertEquals("Perempat Final - Leg 1", Tournament.ROUNDS.get(0).getName());
        assertEquals("Perempat Final - Leg 2", Tournament.ROUNDS.get(1).getName());
        assertEquals("Semi Final - Leg 1", Tournament.ROUNDS.get(2).getName());
        assertEquals("Semi Final - Leg 2", Tournament.ROUNDS.get(3).getName());
        assertEquals("Final", Tournament.ROUNDS.get(4).getName());
        assertFalse(Tournament.ROUNDS.get(0).isDeciding());
        assertTrue(Tournament.ROUNDS.get(1).isDeciding());
        assertTrue(Tournament.ROUNDS.get(4).isDeciding());
    }

    @Test
    void currentRoundFollowsCareerWeek() {
        assertEquals(0, tournament.currentIndex());
        assertEquals("Perempat Final - Leg 1", tournament.currentRound().getName());
        career.nextWeek();
        assertEquals("Perempat Final - Leg 2", tournament.currentRound().getName());
        career.nextWeek();
        career.nextWeek();
        career.nextWeek();
        assertEquals("Final", tournament.currentRound().getName());
        assertFalse(tournament.isOver());
        career.nextWeek();
        assertTrue(tournament.isOver());
        assertThrows(IllegalStateException.class, tournament::currentRound);
    }

    @Test
    void opponentsGetStrongerPerStageAndLegsShareOpponent() {
        String qf1 = tournament.currentOpponent().name();
        career.nextWeek();
        assertEquals(qf1, tournament.currentOpponent().name());
        career.nextWeek();
        assertFalse(qf1.equals(tournament.currentOpponent().name()));
        career.nextWeek();
        career.nextWeek();
        assertNotNull(tournament.currentOpponent());
    }

    @Test
    void firstLegOnlyAccumulatesAggregateAndReportsMood() {
        TieOutcome o = tournament.finishMatch(0, 2, 0);
        assertEquals(TieOutcome.Type.NEXT_LEG, o.type());
        assertFalse(o.isGameOver());
        assertEquals(2, career.getTieFor());
        assertEquals(0, career.getTieAgainst());
        assertTrue(has(GameEventType.LEG_WON, 0));
    }

    @Test
    void firstLegLossAndDrawEvents() {
        tournament.finishMatch(0, 0, 1);
        assertTrue(has(GameEventType.LEG_LOST, 0));
        events.clear();
        career.resetTie();
        tournament.finishMatch(2, 1, 1);
        assertFalse(has(GameEventType.LEG_WON, 2));
        assertFalse(has(GameEventType.LEG_LOST, 2));
    }

    @Test
    void winningOnAggregateAdvancesAndResetsTie() {
        tournament.finishMatch(0, 1, 2);
        TieOutcome o = tournament.finishMatch(1, 2, 0); // agregat 3-2
        assertEquals(TieOutcome.Type.ADVANCED, o.type());
        assertEquals(3, o.aggregateFor());
        assertEquals(2, o.aggregateAgainst());
        assertTrue(o.penaltyLog().isEmpty());
        assertEquals(0, career.getTieFor());
        assertEquals(0, career.getTieAgainst());
        assertTrue(has(GameEventType.TIE_WON, 1));
        assertFalse(tournament.isOver());
    }

    @Test
    void losingOnAggregateEliminatesPlayer() {
        tournament.finishMatch(0, 0, 2);
        TieOutcome o = tournament.finishMatch(1, 1, 0); // agregat 1-2
        assertEquals(TieOutcome.Type.ELIMINATED, o.type());
        assertTrue(o.isGameOver());
        assertTrue(tournament.isEliminated());
        assertTrue(tournament.isOver());
        assertTrue(has(GameEventType.TIE_LOST, 1));
    }

    @Test
    void awayGoalsDoNotMatterAggregateTieGoesToPenalties() {
        tournament.finishMatch(0, 1, 1);
        TieOutcome o = tournament.finishMatch(1, 3, 3); // agregat 4-4
        assertFalse(o.penaltyLog().isEmpty());
        assertTrue(o.type() == TieOutcome.Type.ADVANCED || o.type() == TieOutcome.Type.ELIMINATED);
    }

    @Test
    void finalWinMakesPlayerChampion() {
        TieOutcome o = tournament.finishMatch(4, 2, 1);
        assertEquals(TieOutcome.Type.CHAMPION, o.type());
        assertTrue(tournament.isChampion());
        assertTrue(tournament.isOver());
        assertTrue(has(GameEventType.TIE_WON, 4));
    }

    @Test
    void finalLossEndsTheCareer() {
        TieOutcome o = tournament.finishMatch(4, 0, 1);
        assertEquals(TieOutcome.Type.ELIMINATED, o.type());
        assertTrue(has(GameEventType.TIE_LOST, 4));
    }

    @Test
    void drawnFinalIsDecidedOnPenalties() {
        TieOutcome o = tournament.finishMatch(4, 1, 1);
        assertFalse(o.penaltyLog().isEmpty());
        assertTrue(o.isGameOver() || o.type() == TieOutcome.Type.CHAMPION);
    }

    @Test
    void announceRoundPublishesIntroEventWithIndex() {
        tournament.announceRound();
        assertTrue(has(GameEventType.ROUND_INTRO, 0));
    }

    @Test
    void createMatchUsesCurrentOpponentAndChosenTactic() {
        Match m = tournament.createMatch(Tactic.ATTACKING);
        assertEquals(tournament.currentOpponent().name(), m.getAway().getName());
        assertEquals(Tactic.ATTACKING, m.getHome().getStrategy());
    }

    @Test
    void roundAtRejectsOutOfRangeIndex() {
        assertThrows(IllegalStateException.class, () -> tournament.roundAt(-1));
        assertThrows(IllegalStateException.class, () -> tournament.roundAt(5));
    }

    @Test
    void penaltyShootoutAlwaysHasAWinnerAndTerminates() {
        for (long seed = 0; seed < 2000; seed++) {
            PenaltyShootout.Result r = PenaltyShootout.run(new Random(seed), 50, "A", "B");
            assertTrue(r.playerGoals() != r.opponentGoals(), "seed " + seed);
            assertEquals(r.playerGoals() > r.opponentGoals(), r.playerWon());
            assertFalse(r.log().isEmpty());
            assertTrue(r.log().size() < 60, "seed " + seed);
        }
    }

    @Test
    void betterShootingImprovesPenaltyChanceWithinBounds() {
        assertTrue(PenaltyShootout.playerChance(90) > PenaltyShootout.playerChance(50));
        assertTrue(PenaltyShootout.playerChance(0) >= 50);
        assertTrue(PenaltyShootout.playerChance(100) <= 92);
    }

    @Test
    void goodShooterWinsMorePenaltyShootouts() {
        int weak = 0, strong = 0;
        for (long seed = 0; seed < 3000; seed++) {
            if (PenaltyShootout.run(new Random(seed), 10, "A", "B").playerWon()) weak++;
            if (PenaltyShootout.run(new Random(seed), 95, "A", "B").playerWon()) strong++;
        }
        assertTrue(strong > weak);
    }
}
