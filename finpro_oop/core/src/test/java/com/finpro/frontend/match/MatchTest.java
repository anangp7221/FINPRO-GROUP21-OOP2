package com.finpro.frontend.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.command.PassCommand;
import com.finpro.frontend.command.ShootCommand;
import com.finpro.frontend.event.EventBus;
import com.finpro.frontend.event.GameEvent;
import com.finpro.frontend.event.GameEventType;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MatchTest {
    private Career career;
    private EventBus bus;
    private List<GameEvent> events;

    @BeforeEach
    void setUp() {
        career = new Career(new Player("Tes"));
        bus = new EventBus();
        events = new ArrayList<>();
        bus.subscribe(events::add);
    }

    private Match newMatch(long seed) {
        return new Match(career, new Team("A", Tactic.BALANCED), new Team("B", Tactic.BALANCED), new Random(seed), bus);
    }

    private static void playSkippingAllChances(Match m) {
        int guard = 0;
        while (!m.isFinished() && guard++ < 500) {
            TurnResult tr = m.nextTurn();
            if (tr.type() == TurnType.PLAYER_CHANCE) m.skipChance();
        }
    }

    private int count(GameEventType type) {
        return (int) events.stream().filter(e -> e.type() == type).count();
    }

    private int sumValues(GameEventType type) {
        return events.stream().filter(e -> e.type() == type).mapToInt(GameEvent::value).sum();
    }

    @Test
    void matchPublishesKickoffAndStartsInFirstHalf() {
        Match m = newMatch(1);
        assertEquals(1, count(GameEventType.MATCH_START));
        assertEquals("Babak 1", m.getState().getName());
        assertEquals(0, m.getMinute());
        assertFalse(m.isFinished());
    }

    @Test
    void fullMatchEndsAtMinute90AndPublishesFullTimeOnce() {
        Match m = newMatch(2);
        playSkippingAllChances(m);
        assertTrue(m.isFinished());
        assertEquals(90, m.getMinute());
        assertEquals(1, count(GameEventType.FULL_TIME));
        assertEquals(1, count(GameEventType.HALF_TIME));
    }

    @Test
    void fullTimeAdvancesWeekAndRestoresEnergy() {
        career.getPlayer().changeEnergy(-60);
        Match m = newMatch(3);
        playSkippingAllChances(m);
        assertEquals(2, career.getWeek());
        assertEquals(Player.MAX_ENERGY, career.getPlayer().getEnergy());
    }

    @Test
    void scoreMatchesPublishedGoalEvents() {
        for (long seed = 0; seed < 100; seed++) {
            events.clear();
            Career c = new Career(new Player("Tes"));
            Match m = new Match(c, new Team("A", Tactic.ATTACKING), new Team("B", Tactic.BALANCED), new Random(seed), bus);
            playSkippingAllChances(m);
            int homeFromEvents = sumValues(GameEventType.PLAYER_GOAL) + sumValues(GameEventType.TEAM_GOAL);
            assertEquals(homeFromEvents, m.getHome().getGoals(), "seed " + seed);
            assertEquals(sumValues(GameEventType.GOAL_CONCEDED), m.getAway().getGoals(), "seed " + seed);
        }
    }

    @Test
    void finishedMatchKeepsReturningFullTime() {
        Match m = newMatch(4);
        playSkippingAllChances(m);
        assertEquals(TurnType.FULL_TIME, m.nextTurn().type());
        assertEquals(TurnType.FULL_TIME, m.nextTurn().type());
        assertEquals(2, career.getWeek()); // pekan tidak naik dua kali
    }

    @Test
    void cannotAdvanceWhileChanceIsOpen() {
        Match m = newMatch(5);
        int guard = 0;
        while (!m.isAwaitingPlayer() && guard++ < 100) m.nextTurn();
        assertTrue(m.isAwaitingPlayer());
        assertThrows(IllegalStateException.class, m::nextTurn);
    }

    @Test
    void playerActionsRequireAnOpenChance() {
        Match m = newMatch(6);
        CommandResult r = m.playerAct(new PassCommand(career, new Random()));
        assertFalse(r.success());
        assertFalse(m.skipChance().success());
        assertFalse(m.undoLast().success());
        assertFalse(m.canUndo());
    }

    private Match matchWithOpenChance(long seed) {
        Match m = newMatch(seed);
        int guard = 0;
        while (!m.isAwaitingPlayer() && guard++ < 100) m.nextTurn();
        assertTrue(m.isAwaitingPlayer());
        return m;
    }

    @Test
    void passThenUndoRestoresEnergyAndKeepsChanceOpen() {
        Match m = matchWithOpenChance(7);
        int before = career.getPlayer().getEnergy();
        assertTrue(m.playerAct(new PassCommand(career, new Random(1))).success());
        assertTrue(m.canUndo());
        assertTrue(m.undoLast().success());
        assertEquals(before, career.getPlayer().getEnergy());
        assertFalse(m.canUndo());
        assertTrue(m.isAwaitingPlayer());
    }

    @Test
    void shootingClosesTheChance() {
        Match m = matchWithOpenChance(8);
        assertTrue(m.playerAct(new ShootCommand(career, new Random(1))).success());
        assertFalse(m.isAwaitingPlayer());
        assertFalse(m.canUndo()); // setelah tembakan tidak bisa dibatalkan
    }

    @Test
    void playerGoalIsCountedForHomeTeam() {
        Match m = matchWithOpenChance(9);
        Random alwaysGoal = new Random() {
            @Override public int nextInt(int bound) { return 0; }
        };
        m.playerAct(new ShootCommand(career, alwaysGoal));
        assertEquals(1, m.getHome().getGoals());
        assertEquals(1, count(GameEventType.PLAYER_GOAL));
    }

    @Test
    void failedActionDueToLowEnergyDoesNotCloseChance() {
        Match m = matchWithOpenChance(10);
        career.getPlayer().changeEnergy(-100);
        CommandResult r = m.playerAct(new ShootCommand(career, new Random()));
        assertFalse(r.success());
        assertTrue(m.isAwaitingPlayer());
        assertTrue(m.skipChance().success());
    }

    @Test
    void halftimeAllowsStrategyChangeAndRestoresEnergy() {
        Match m = newMatch(11);
        int guard = 0;
        while (!(m.getState() instanceof HalfTimeState) && guard++ < 200) {
            TurnResult tr = m.nextTurn();
            if (tr.type() == TurnType.PLAYER_CHANCE) m.skipChance();
        }
        assertTrue(m.getState() instanceof HalfTimeState);
        assertEquals(45, m.getMinute());
        career.getPlayer().changeEnergy(-50);
        m.getHome().setStrategy(Tactic.ATTACKING);
        TurnResult tr = m.nextTurn();
        assertEquals(TurnType.BREAK, tr.type());
        assertEquals("Babak 2", m.getState().getName());
        assertTrue(career.getPlayer().getEnergy() > 50);
        assertEquals(Tactic.ATTACKING, m.getHome().getStrategy());
    }

    @Test
    void manyRandomMatchesAlwaysTerminateWithConsistentState() {
        for (long seed = 0; seed < 300; seed++) {
            Career c = new Career(new Player("Tes"));
            Match m = new Match(c, new Team("A", Tactic.random(new Random(seed))),
                    new Team("B", Tactic.random(new Random(seed + 1))), new Random(seed), bus);
            int guard = 0;
            while (!m.isFinished() && guard++ < 500) {
                TurnResult tr = m.nextTurn();
                if (tr.type() == TurnType.PLAYER_CHANCE) {
                    m.playerAct(new PassCommand(c, new Random(seed)));
                    if (!m.playerAct(new ShootCommand(c, new Random(seed))).success()) m.skipChance();
                    if (m.isAwaitingPlayer()) m.skipChance();
                }
            }
            assertTrue(m.isFinished(), "seed " + seed);
            assertTrue(m.getHome().getGoals() >= 0 && m.getAway().getGoals() >= 0);
            assertEquals(2, c.getWeek(), "seed " + seed);
        }
    }

    @Test
    void scaledStrategyAddsBonusToBaseTactic() {
        ScaledStrategy s = new ScaledStrategy(Tactic.BALANCED, 5, 2);
        assertEquals(Tactic.BALANCED.scoreChance() + 5, s.scoreChance());
        assertEquals(Tactic.BALANCED.defenseRating() + 2, s.defenseRating());
        assertEquals(Tactic.BALANCED.attackWeight(), s.attackWeight());
        assertEquals("Seimbang", s.getName());
    }

    @Test
    void teamRejectsNullStrategy() {
        Team t = new Team("A", Tactic.BALANCED);
        assertThrows(IllegalArgumentException.class, () -> t.setStrategy(null));
    }
}
