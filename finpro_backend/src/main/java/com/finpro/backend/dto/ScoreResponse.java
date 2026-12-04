package com.finpro.backend.dto;

import com.finpro.backend.model.Score;
import java.time.Instant;

public record ScoreResponse(
        Long id,
        String username,
        String playerName,
        int goals,
        int assists,
        Instant createdAt) {
    public static ScoreResponse from(Score s) {
        return new ScoreResponse(
                s.getId(),
                s.getUser().getUsername(),
                s.getPlayerName(),
                s.getGoals(),
                s.getAssists(),
                s.getCreatedAt());
    }
}
