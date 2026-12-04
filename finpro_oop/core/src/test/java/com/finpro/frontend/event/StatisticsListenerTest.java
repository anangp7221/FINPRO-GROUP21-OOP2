package com.finpro.frontend.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.finpro.frontend.model.CareerRecord;
import org.junit.jupiter.api.Test;

class StatisticsListenerTest {
    @Test
    void goalsAndAssistsAreCounted() {
        CareerRecord record = new CareerRecord();
        StatisticsListener l = new StatisticsListener(() -> record);
        l.onEvent(new GameEvent(GameEventType.PLAYER_GOAL, "g", 1));
        l.onEvent(new GameEvent(GameEventType.PLAYER_GOAL, "g", 2));
        l.onEvent(new GameEvent(GameEventType.PLAYER_ASSIST, "a", 1));
        assertEquals(3, record.getGoals());
        assertEquals(1, record.getAssists());
    }

    @Test
    void fullTimeCountsWinDrawLoss() {
        CareerRecord record = new CareerRecord();
        StatisticsListener l = new StatisticsListener(() -> record);
        l.onEvent(new GameEvent(GameEventType.FULL_TIME, "", 1));
        l.onEvent(new GameEvent(GameEventType.FULL_TIME, "", 0));
        l.onEvent(new GameEvent(GameEventType.FULL_TIME, "", -1));
        l.onEvent(new GameEvent(GameEventType.FULL_TIME, "", -1));
        assertEquals(4, record.getMatches());
        assertEquals(1, record.getWins());
        assertEquals(1, record.getDraws());
        assertEquals(2, record.getLosses());
    }

    @Test
    void otherEventsDoNotChangeRecord() {
        CareerRecord record = new CareerRecord();
        StatisticsListener l = new StatisticsListener(() -> record);
        l.onEvent(new GameEvent(GameEventType.GOAL_CONCEDED, "", 1));
        l.onEvent(new GameEvent(GameEventType.TEAM_GOAL, "", 1));
        l.onEvent(new GameEvent(GameEventType.HALF_TIME, "", 0));
        assertEquals(0, record.getGoals());
        assertEquals(0, record.getMatches());
    }

    @Test
    void missingRecordIsIgnoredWithoutError() {
        StatisticsListener l = new StatisticsListener(() -> null);
        l.onEvent(new GameEvent(GameEventType.PLAYER_GOAL, "g", 1));
    }
}
