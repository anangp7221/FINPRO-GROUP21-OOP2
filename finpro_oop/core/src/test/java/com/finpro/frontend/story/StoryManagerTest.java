package com.finpro.frontend.story;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.event.EventBus;
import com.finpro.frontend.event.GameEvent;
import com.finpro.frontend.event.GameEventType;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StoryManagerTest {
    private Career career;
    private EventBus bus;
    private StoryManager story;
    private List<GameEvent> events;

    @BeforeEach
    void setUp() {
        career = new Career(new Player("Kelvin"));
        bus = new EventBus();
        story = new StoryManager(career, bus, StoryBook.defaultBook());
        bus.subscribe(story);
        events = new ArrayList<>();
        bus.subscribe(events::add);
    }

    @Test
    void roundIntroStartsMatchingScene() {
        bus.publish(GameEventType.ROUND_INTRO, "x", 0);
        assertEquals(StoryBook.INTRO_QF, story.getCurrentScene().id());
    }

    @Test
    void roundIntroForSecondLegStartsNothing() {
        bus.publish(GameEventType.ROUND_INTRO, "x", 1);
        assertFalse(story.hasActiveScene());
    }

    @Test
    void eachTriggerMapsToItsScene() {
        String[][] cases = {
            {"ROUND_INTRO", "2", StoryBook.INTRO_SF},
            {"ROUND_INTRO", "4", StoryBook.INTRO_FINAL},
            {"LEG_WON", "0", StoryBook.WIN_INTERVIEW},
            {"LEG_LOST", "2", StoryBook.LOSS_LOCKER_ROOM},
            {"TIE_WON", "1", StoryBook.QF_ADVANCE},
            {"TIE_WON", "3", StoryBook.SF_ADVANCE},
            {"TIE_WON", "4", StoryBook.TROPHY},
            {"TIE_LOST", "1", StoryBook.ELIMINATED},
            {"TIE_LOST", "3", StoryBook.ELIMINATED},
            {"TIE_LOST", "4", StoryBook.FINAL_LOST},
        };
        for (String[] c : cases) {
            StoryManager fresh = new StoryManager(career, new EventBus(), StoryBook.defaultBook());
            fresh.onEvent(new GameEvent(GameEventType.valueOf(c[0]), "x", Integer.parseInt(c[1])));
            assertNotNull(fresh.getCurrentScene(), c[0] + " " + c[1]);
            assertEquals(c[2], fresh.getCurrentScene().id());
        }
    }

    @Test
    void halftimeTalkOnlyWhenTrailing() {
        bus.publish(GameEventType.HALF_TIME, "x", 1);
        assertFalse(story.hasActiveScene());
        bus.publish(GameEventType.HALF_TIME, "x", 0);
        assertFalse(story.hasActiveScene());
        bus.publish(GameEventType.HALF_TIME, "x", -1);
        assertEquals(StoryBook.HALFTIME_TALK, story.getCurrentScene().id());
    }

    @Test
    void activeSceneIgnoresNewTriggers() {
        bus.publish(GameEventType.LEG_WON, "x", 0);
        bus.publish(GameEventType.LEG_LOST, "x", 0);
        assertEquals(StoryBook.WIN_INTERVIEW, story.getCurrentScene().id());
    }

    @Test
    void playerNamePlaceholderIsReplaced() {
        bus.publish(GameEventType.ROUND_INTRO, "x", 0);
        assertTrue(story.currentText().contains("Kelvin"));
        assertFalse(story.currentText().contains("{nama}"));
    }

    @Test
    void choosingAppliesStatAndPublishesStatChanged() {
        bus.publish(GameEventType.LEG_WON, "x", 0);
        CommandResult r = story.choose(0); // Puji rekan setim: PASSING +1
        assertTrue(r.success());
        assertEquals(51, career.getPlayer().getStat(Stat.PASSING));
        assertFalse(story.hasActiveScene());
        assertTrue(events.stream().anyMatch(e -> e.type() == GameEventType.STAT_CHANGED && e.value() == 1));
    }

    @Test
    void choiceCanLeadToNextSceneAndCostEnergy() {
        bus.publish(GameEventType.LEG_WON, "x", 0);
        story.choose(1); // latihan ekstra: SHOOTING +1, energi -5, lanjut COACH_NOTICE
        assertEquals(StoryBook.COACH_NOTICE, story.getCurrentScene().id());
        assertEquals(51, career.getPlayer().getStat(Stat.SHOOTING));
        assertEquals(95, career.getPlayer().getEnergy());
    }

    @Test
    void statRequirementBlocksChoiceUntilMet() {
        story.start(StoryBook.COACH_NOTICE);
        assertFalse(story.canChoose(1)); // butuh SHOOTING 55
        CommandResult blocked = story.choose(1);
        assertFalse(blocked.success());
        assertTrue(story.hasActiveScene());
        assertEquals(50, career.getPlayer().getStat(Stat.SHOOTING));

        career.getPlayer().changeStat(Stat.SHOOTING, 5);
        assertTrue(story.canChoose(1));
        assertTrue(story.choose(1).success());
        assertEquals(57, career.getPlayer().getStat(Stat.SHOOTING));
    }

    @Test
    void choiceFailsWhenEnergyWouldGoNegative() {
        career.getPlayer().changeEnergy(-98); // sisa 2
        story.start(StoryBook.WIN_INTERVIEW);
        assertFalse(story.canChoose(1)); // butuh energi 5
        assertTrue(story.canChoose(0));
    }

    @Test
    void invalidChoiceIndexAndNoActiveSceneAreHandled() {
        assertFalse(story.choose(0).success());
        story.start(StoryBook.WIN_INTERVIEW);
        assertFalse(story.choose(9).success());
        assertFalse(story.choose(-1).success());
        assertFalse(story.canChoose(9));
    }

    @Test
    void unknownSceneDoesNotStart() {
        assertFalse(story.start("TIDAK_ADA"));
        assertFalse(story.hasActiveScene());
    }

    @Test
    void storyBookIsConsistent() {
        StoryBook book = StoryBook.defaultBook();
        assertTrue(book.size() >= 12);
        for (StoryScene scene : book.all()) {
            assertFalse(scene.text().isBlank(), scene.id());
            assertFalse(scene.choices().isEmpty(), scene.id());
            assertTrue(scene.choices().size() <= 3, scene.id() + " lebih dari 3 pilihan (UI hanya menampilkan 3)");
            for (StoryChoice c : scene.choices()) {
                assertFalse(c.label().isBlank(), scene.id());
                assertFalse(c.resultText().isBlank(), scene.id());
                if (c.nextSceneId() != null) {
                    assertTrue(book.contains(c.nextSceneId()), scene.id() + " -> " + c.nextSceneId());
                }
            }
        }
        String[] triggers = {StoryBook.INTRO_QF, StoryBook.INTRO_SF, StoryBook.INTRO_FINAL, StoryBook.HALFTIME_TALK,
            StoryBook.WIN_INTERVIEW, StoryBook.LOSS_LOCKER_ROOM, StoryBook.QF_ADVANCE, StoryBook.SF_ADVANCE,
            StoryBook.TROPHY, StoryBook.FINAL_LOST, StoryBook.ELIMINATED};
        for (String id : triggers) assertTrue(book.contains(id), id);
    }

    @Test
    void everySceneCanBeFinishedFromStartWithoutGettingStuck() {
        StoryBook book = StoryBook.defaultBook();
        for (StoryScene start : book.all()) {
            Career c = new Career(new Player("T"));
            c.getPlayer().changeStat(Stat.SHOOTING, 50);
            c.getPlayer().changeStat(Stat.STAMINA, 50);
            StoryManager m = new StoryManager(c, new EventBus(), book);
            m.start(start.id());
            int guard = 0;
            while (m.hasActiveScene() && guard++ < 20) {
                int pick = -1;
                for (int i = 0; i < m.getCurrentScene().choices().size(); i++) {
                    if (m.canChoose(i)) { pick = i; break; }
                }
                assertTrue(pick >= 0, "tidak ada pilihan yang bisa dipilih di " + m.getCurrentScene().id());
                m.choose(pick);
            }
            assertFalse(m.hasActiveScene(), "cerita " + start.id() + " tidak pernah selesai");
        }
    }
}
