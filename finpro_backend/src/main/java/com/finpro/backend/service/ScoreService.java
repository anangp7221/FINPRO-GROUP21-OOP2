package com.finpro.backend.service;

import com.finpro.backend.dto.ScoreRequest;
import com.finpro.backend.dto.ScoreResponse;
import com.finpro.backend.model.Score;
import com.finpro.backend.model.User;
import com.finpro.backend.repository.ScoreRepository;
import com.finpro.backend.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ScoreService {
    private static final int MAX_LIMIT = 100;

    private final ScoreRepository scores;
    private final UserRepository users;

    public ScoreService(ScoreRepository scores, UserRepository users) {
        this.scores = scores;
        this.users = users;
    }

    public ScoreResponse submit(String username, ScoreRequest req) {
        User user = findUser(username);
        Score saved = scores.save(new Score(user, req.playerName().trim(), req.goals(), req.assists()));
        return ScoreResponse.from(saved);
    }

    public List<ScoreResponse> mine(String username) {
        return scores.findByUserOrderByCreatedAtDesc(findUser(username)).stream()
                .map(ScoreResponse::from)
                .toList();
    }

    public List<ScoreResponse> leaderboard(int limit) {
        int size = Math.max(1, Math.min(limit, MAX_LIMIT));
        return scores.findLeaderboard(PageRequest.of(0, size)).stream()
                .map(ScoreResponse::from)
                .toList();
    }

    private User findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User tidak ditemukan"));
    }
}
