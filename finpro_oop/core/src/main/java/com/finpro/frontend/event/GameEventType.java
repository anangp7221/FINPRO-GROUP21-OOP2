package com.finpro.frontend.event;

public enum GameEventType {
    MATCH_START,
    PLAYER_CHANCE,
    PLAYER_GOAL,
    PLAYER_ASSIST,
    TEAM_GOAL,
    GOAL_CONCEDED,
    HALF_TIME,   // value = selisih skor (home - away)
    FULL_TIME,   // value = 1 menang, 0 seri, -1 kalah
    STAT_CHANGED,
    ROUND_INTRO, // value = index ronde (0..4)
    LEG_WON,     // leg pertama menang, value = index ronde
    LEG_LOST,    // leg pertama kalah, value = index ronde
    TIE_WON,     // lolos, value = index ronde
    TIE_LOST,    // tersingkir, value = index ronde
    STORY_SCENE
}
