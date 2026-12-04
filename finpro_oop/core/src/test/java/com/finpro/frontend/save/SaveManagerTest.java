package com.finpro.frontend.save;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SaveManagerTest {
    private SaveManager manager;
    private Path dir;
    private Path file;

    @BeforeEach
    void setUp() throws IOException {
        manager = new SaveManager();
        dir = Files.createTempDirectory("finpro-save-test");
        file = dir.resolve("career.sav");
    }

    private static Career sampleCareer() {
        Career c = new Career(new Player("Kelvin A"));
        c.getPlayer().changeStat(Stat.PASSING, 12);
        c.getPlayer().changeStat(Stat.SHOOTING, -7);
        c.getPlayer().changeEnergy(-35);
        c.restoreProgress(4, 123.5);
        c.getRecord().restore(3, 2, 1, 0, 5, 2);
        c.restoreTie(2, 1);
        return c;
    }

    /** Menulis ulang file save dengan isi bebas tapi checksum yang benar. */
    private void writeWithValidChecksum(String body) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(body.getBytes(StandardCharsets.UTF_8));
        Files.writeString(file, body + "checksum=" + Long.toHexString(crc.getValue()) + "\n");
    }

    @Test
    void saveThenLoadRestoresEverything() throws Exception {
        manager.save(sampleCareer(), file);
        Career loaded = manager.load(file);
        assertEquals("Kelvin A", loaded.getPlayer().getName());
        assertEquals(62, loaded.getPlayer().getStat(Stat.PASSING));
        assertEquals(43, loaded.getPlayer().getStat(Stat.SHOOTING));
        assertEquals(50, loaded.getPlayer().getStat(Stat.STAMINA));
        assertEquals(65, loaded.getPlayer().getEnergy());
        assertEquals(4, loaded.getWeek());
        assertEquals(123.5, loaded.getPlayTimeSeconds(), 0.0001);
        assertEquals(3, loaded.getRecord().getMatches());
        assertEquals(2, loaded.getRecord().getWins());
        assertEquals(1, loaded.getRecord().getDraws());
        assertEquals(5, loaded.getRecord().getGoals());
        assertEquals(2, loaded.getRecord().getAssists());
        assertEquals(2, loaded.getTieFor());
        assertEquals(1, loaded.getTieAgainst());
    }

    @Test
    void saveCreatesMissingFolderAndLeavesNoTempFile() throws Exception {
        Path nested = dir.resolve("a").resolve("b").resolve("career.sav");
        manager.save(sampleCareer(), nested);
        assertTrue(Files.exists(nested));
        assertFalse(Files.exists(nested.resolveSibling("career.sav.tmp")));
    }

    @Test
    void saveOverwritesPreviousFile() throws Exception {
        manager.save(sampleCareer(), file);
        Career other = new Career(new Player("Baru"));
        manager.save(other, file);
        assertEquals("Baru", manager.load(file).getPlayer().getName());
    }

    @Test
    void playerNameWithEqualsSignAndNewlineSurvives() throws Exception {
        Career c = new Career(new Player("a=b\nc"));
        manager.save(c, file);
        assertEquals("a=b c", manager.load(file).getPlayer().getName());
    }

    @Test
    void blankNameIsSavedAsDefault() throws Exception {
        manager.save(new Career(new Player("   ")), file);
        assertEquals("Pemain", manager.load(file).getPlayer().getName());
    }

    @Test
    void missingFileIsPlainSaveExceptionNotCorrupt() {
        SaveException e = assertThrows(SaveException.class, () -> manager.load(dir.resolve("tidak-ada.sav")));
        assertFalse(e instanceof CorruptSaveException);
    }

    @Test
    void editedFileFailsChecksum() throws Exception {
        manager.save(sampleCareer(), file);
        Files.writeString(file, Files.readString(file).replace("week=4", "week=5"));
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void garbageAndEmptyFilesAreCorrupt() throws Exception {
        Files.writeString(file, "sampah acak tanpa format\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
        Files.writeString(file, "");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void binaryGarbageIsCorruptNotCrash() throws Exception {
        Files.write(file, new byte[] {(byte) 0xff, (byte) 0xfe, 0, 1, 2, (byte) 0xc3, 0x28});
        assertThrows(SaveException.class, () -> manager.load(file));
    }

    @Test
    void truncatedFileIsCorrupt() throws Exception {
        manager.save(sampleCareer(), file);
        String text = Files.readString(file);
        Files.writeString(file, text.substring(0, text.length() / 2));
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void outOfRangeValueIsRejectedEvenWithValidChecksum() throws Exception {
        writeWithValidChecksum("version=1\nname=X\nweek=1\nplayTime=0.0\nenergy=999\n"
                + "stat.PASSING=50\nstat.SHOOTING=50\nstat.STAMINA=50\n"
                + "record.matches=0\nrecord.wins=0\nrecord.draws=0\nrecord.losses=0\nrecord.goals=0\nrecord.assists=0\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void nonNumericValueIsRejected() throws Exception {
        writeWithValidChecksum("version=1\nname=X\nweek=abc\nplayTime=0.0\nenergy=50\n"
                + "stat.PASSING=50\nstat.SHOOTING=50\nstat.STAMINA=50\n"
                + "record.matches=0\nrecord.wins=0\nrecord.draws=0\nrecord.losses=0\nrecord.goals=0\nrecord.assists=0\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void missingRequiredKeyIsRejected() throws Exception {
        writeWithValidChecksum("version=1\nname=X\nweek=1\nplayTime=0.0\nenergy=50\nstat.PASSING=50\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void unsupportedVersionIsRejected() throws Exception {
        writeWithValidChecksum("version=99\nname=X\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void negativePlayTimeIsRejected() throws Exception {
        writeWithValidChecksum("version=1\nname=X\nweek=1\nplayTime=-5.0\nenergy=50\n"
                + "stat.PASSING=50\nstat.SHOOTING=50\nstat.STAMINA=50\n"
                + "record.matches=0\nrecord.wins=0\nrecord.draws=0\nrecord.losses=0\nrecord.goals=0\nrecord.assists=0\n");
        assertThrows(CorruptSaveException.class, () -> manager.load(file));
    }

    @Test
    void oldSaveWithoutTieKeysStillLoads() throws Exception {
        writeWithValidChecksum("version=1\nname=Lama\nweek=3\nplayTime=10.0\nenergy=80\n"
                + "stat.PASSING=55\nstat.SHOOTING=60\nstat.STAMINA=45\n"
                + "record.matches=2\nrecord.wins=1\nrecord.draws=1\nrecord.losses=0\nrecord.goals=3\nrecord.assists=1\n");
        Career c = manager.load(file);
        assertEquals("Lama", c.getPlayer().getName());
        assertEquals(3, c.getWeek());
        assertEquals(0, c.getTieFor());
        assertEquals(0, c.getTieAgainst());
    }
}
