package com.finpro.backend.controller;

import com.finpro.backend.dto.ScoreRequest;
import com.finpro.backend.dto.ScoreResponse;
import com.finpro.backend.service.ScoreService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {
    private final ScoreService scores;

    public ScoreController(ScoreService scores) {
        this.scores = scores;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreResponse submit(Authentication authentication, @Valid @RequestBody ScoreRequest req) {
        return scores.submit(authentication.getName(), req);
    }

    @GetMapping("/me")
    public List<ScoreResponse> mine(Authentication authentication) {
        return scores.mine(authentication.getName());
    }

    @GetMapping("/leaderboard")
    public List<ScoreResponse> leaderboard(@RequestParam(defaultValue = "10") int limit) {
        return scores.leaderboard(limit);
    }
}
