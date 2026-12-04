package com.finpro.frontend.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandTest {
    /** Random yang selalu mengembalikan angka tetap, supaya hasil Command bisa dipastikan. */
    static class FixedRandom extends Random {
        private final int value;
        FixedRandom(int value) { this.value = value; }
        @Override public int nextInt(int bound) { return Math.min(value, bound - 1); }
    }

    private Career career;

    @BeforeEach
    void setUp() { career = new Career(new Player("Tes")); }

    @Test
    void passSuccessAddsPassAndCostsEnergy() {
        Command pass = new PassCommand(career, new FixedRandom(0));
        assertTrue(pass.canExecute());
        pass.execute();
        assertEquals(1, career.getMatchStats().getPasses());
        assertTrue(career.getMatchStats().isPendingPass());
        assertEquals(100 - PassCommand.ENERGY_COST, career.getPlayer().getEnergy());
    }

    @Test
    void passUndoRestoresEverything() {
        Command pass = new PassCommand(career, new FixedRandom(0));
        pass.execute();
        pass.undo();
        assertEquals(0, career.getMatchStats().getPasses());
        assertFalse(career.getMatchStats().isPendingPass());
        assertEquals(100, career.getPlayer().getEnergy());
    }

    @Test
    void shootGoalAndMissAreDeterministicWithFixedRandom() {
        new ShootCommand(career, new FixedRandom(0)).execute();
        assertEquals(1, career.getMatchStats().getGoals());
        new ShootCommand(career, new FixedRandom(99)).execute();
        assertEquals(1, career.getMatchStats().getGoals());
    }

    @Test
    void successfulPassBoostsNextShotAndGivesAssist() {
        // SHOOTING 50 -> peluang dasar 33%, +10% kalau didahului umpan sukses
        new ShootCommand(career, new FixedRandom(40)).execute();
        assertEquals(0, career.getMatchStats().getGoals()); // tanpa umpan: 40 >= 33

        new PassCommand(career, new FixedRandom(0)).execute();
        new ShootCommand(career, new FixedRandom(40)).execute(); // dengan umpan: 40 < 43
        assertEquals(1, career.getMatchStats().getGoals());
        assertEquals(1, career.getMatchStats().getAssists());
        assertFalse(career.getMatchStats().isPendingPass());
    }

    @Test
    void shootUndoRestoresGoalAssistAndPendingPass() {
        new PassCommand(career, new FixedRandom(0)).execute();
        Command shoot = new ShootCommand(career, new FixedRandom(0));
        shoot.execute();
        shoot.undo();
        assertEquals(0, career.getMatchStats().getGoals());
        assertEquals(0, career.getMatchStats().getAssists());
        assertTrue(career.getMatchStats().isPendingPass());
        assertEquals(100 - PassCommand.ENERGY_COST, career.getPlayer().getEnergy());
    }

    @Test
    void cannotExecuteWithoutEnoughEnergy() {
        career.getPlayer().changeEnergy(-98); // sisa 2
        assertFalse(new PassCommand(career, new Random()).canExecute());
        assertFalse(new ShootCommand(career, new Random()).canExecute());
        assertFalse(new TrainCommand(career, Stat.PASSING).canExecute());
    }

    @Test
    void trainRaisesStatAndUndoRestoresIt() {
        Command train = new TrainCommand(career, Stat.SHOOTING);
        train.execute();
        assertEquals(50 + TrainCommand.GAIN, career.getPlayer().getStat(Stat.SHOOTING));
        assertEquals(100 - TrainCommand.ENERGY_COST, career.getPlayer().getEnergy());
        train.undo();
        assertEquals(50, career.getPlayer().getStat(Stat.SHOOTING));
        assertEquals(100, career.getPlayer().getEnergy());
    }

    @Test
    void trainDoesNotExceedMaxStatAndUndoStaysCorrect() {
        career.getPlayer().changeStat(Stat.PASSING, 49); // 99
        Command train = new TrainCommand(career, Stat.PASSING);
        train.execute();
        assertEquals(Player.MAX_STAT, career.getPlayer().getStat(Stat.PASSING));
        train.undo();
        assertEquals(99, career.getPlayer().getStat(Stat.PASSING));
    }

    @Test
    void historyLogsExecutesAndUndoes() {
        CommandHistory history = new CommandHistory();
        CommandResult ok = history.execute(new TrainCommand(career, Stat.STAMINA));
        assertTrue(ok.success());
        assertTrue(history.canUndo());
        assertTrue(history.undo().success());
        assertFalse(history.canUndo());
        assertFalse(history.undo().success());
        assertEquals(2, history.getLog().size());
    }

    @Test
    void historyRejectsCommandThatCannotExecute() {
        career.getPlayer().changeEnergy(-100);
        CommandHistory history = new CommandHistory();
        assertFalse(history.execute(new ShootCommand(career, new Random())).success());
        assertEquals(0, history.size());
    }
}
