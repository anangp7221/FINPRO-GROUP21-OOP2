package com.finpro.frontend.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.event.GameEventType;
import com.finpro.frontend.model.Career;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameManagerTest {
    private GameManager gm;
    private Path file;

    @BeforeEach
    void setUp() throws Exception {
        gm = GameManager.getInstance();
        gm.reset();
        file = Files.createTempDirectory("finpro-gm-test").resolve("career.sav");
        gm.setSavePath(file);
    }

    @Test
    void isSingleton() {
        assertSame(GameManager.getInstance(), GameManager.getInstance());
    }

    @Test
    void careerAccessWithoutCareerFailsClearly() {
        assertFalse(gm.hasCareer());
        assertThrows(IllegalStateException.class, gm::getCareer);
    }

    @Test
    void saveWithoutCareerFailsGracefully() {
        CommandResult r = gm.saveCareer();
        assertFalse(r.success());
    }

    @Test
    void saveAndLoadRoundTrip() {
        Career c = gm.newCareer("Budi");
        c.nextWeek();
        assertTrue(gm.saveCareer().success());
        assertTrue(gm.hasSave());
        gm.reset();
        CommandResult r = gm.loadCareer();
        assertTrue(r.success());
        assertEquals("Budi", gm.getCareer().getPlayer().getName());
        assertEquals(2, gm.getCareer().getWeek());
    }

    @Test
    void loadMissingFileKeepsCurrentCareer() {
        Career c = gm.newCareer("Tetap");
        CommandResult r = gm.loadCareer();
        assertFalse(r.success());
        assertSame(c, gm.getCareer());
    }

    @Test
    void corruptSaveIsQuarantinedAndDoesNotCrash() throws Exception {
        Career c = gm.newCareer("Aman");
        gm.saveCareer();
        Files.writeString(file, "rusak total");
        CommandResult r = gm.loadCareer();
        assertFalse(r.success());
        assertTrue(Files.exists(file.resolveSibling("career.sav.corrupt")));
        assertFalse(gm.hasSave());
        assertSame(c, gm.getCareer()); // karier yang berjalan tidak ikut rusak
    }

    @Test
    void goalEventsUpdateCareerRecordThroughSharedBus() {
        Career c = gm.newCareer("Statistik");
        gm.getEventBus().publish(GameEventType.PLAYER_GOAL, "GOL!", 1);
        gm.getEventBus().publish(GameEventType.FULL_TIME, "selesai", 1);
        assertEquals(1, c.getRecord().getGoals());
        assertEquals(1, c.getRecord().getWins());
        assertEquals(2, gm.getEventLog().getLines().size());
    }

    @Test
    void newCareerClearsEventLog() {
        gm.newCareer("A");
        gm.getEventBus().publish(GameEventType.PLAYER_GOAL, "GOL!", 1);
        gm.newCareer("B");
        assertEquals(0, gm.getEventLog().getLines().size());
    }
}
