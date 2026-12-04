package com.finpro.frontend.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {
    @Test
    void subscriberReceivesPublishedEvent() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(received::add);
        bus.publish(GameEventType.PLAYER_GOAL, "GOL!", 1);
        assertEquals(1, received.size());
        assertEquals(GameEventType.PLAYER_GOAL, received.get(0).type());
        assertEquals("GOL!", received.get(0).message());
        assertEquals(1, received.get(0).value());
    }

    @Test
    void allSubscribersAreNotified() {
        EventBus bus = new EventBus();
        int[] count = {0};
        bus.subscribe(e -> count[0]++);
        bus.subscribe(e -> count[0]++);
        bus.subscribe(e -> count[0]++);
        bus.publish(GameEventType.HALF_TIME, "x", 0);
        assertEquals(3, count[0]);
    }

    @Test
    void unsubscribeStopsNotifications() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener l = received::add;
        bus.subscribe(l);
        bus.publish(GameEventType.MATCH_START, "a", 0);
        bus.unsubscribe(l);
        bus.publish(GameEventType.MATCH_START, "b", 0);
        assertEquals(1, received.size());
    }

    @Test
    void sameListenerIsNotAddedTwice() {
        EventBus bus = new EventBus();
        int[] count = {0};
        GameEventListener l = e -> count[0]++;
        bus.subscribe(l);
        bus.subscribe(l);
        bus.publish(GameEventType.MATCH_START, "a", 0);
        assertEquals(1, count[0]);
    }

    @Test
    void nullListenerIsIgnored() {
        EventBus bus = new EventBus();
        bus.subscribe(null);
        bus.publish(GameEventType.MATCH_START, "a", 0); // tidak boleh error
    }

    @Test
    void failingListenerDoesNotBreakOthers() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(e -> { throw new IllegalStateException("sengaja error"); });
        bus.subscribe(received::add);
        bus.publish(GameEventType.PLAYER_GOAL, "GOL!", 1);
        assertEquals(1, received.size());
    }

    @Test
    void listenerMayPublishAnotherEventWhileHandling() {
        EventBus bus = new EventBus();
        List<GameEventType> order = new ArrayList<>();
        bus.subscribe(e -> {
            order.add(e.type());
            if (e.type() == GameEventType.FULL_TIME) {
                bus.publish(GameEventType.STORY_SCENE, "cerita", 0);
            }
        });
        bus.publish(GameEventType.FULL_TIME, "x", 1);
        assertTrue(order.contains(GameEventType.STORY_SCENE));
        assertEquals(2, order.size());
    }

    @Test
    void logListenerKeepsMatchEventsButSkipsStoryText() {
        EventLogListener log = new EventLogListener();
        log.onEvent(new GameEvent(GameEventType.PLAYER_GOAL, "GOL!", 1));
        log.onEvent(new GameEvent(GameEventType.STORY_SCENE, "teks cerita panjang", 0));
        assertEquals(1, log.getLines().size());
        assertEquals("GOL!", log.getLines().get(0));
        log.clear();
        assertEquals(0, log.getLines().size());
    }

    @Test
    void logLastReturnsNewestLines() {
        EventLogListener log = new EventLogListener();
        for (int i = 1; i <= 5; i++) log.onEvent(new GameEvent(GameEventType.TEAM_GOAL, "g" + i, 1));
        assertEquals(List.of("g4", "g5"), log.last(2));
        assertEquals(5, log.last(99).size());
    }
}
