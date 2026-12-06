package com.kelompok12.backend.controller;

import com.kelompok12.backend.model.PlayerScore;
import com.kelompok12.backend.service.LeaderboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    // POST /api/leaderboard
    @PostMapping
    public ResponseEntity<PlayerScore> submitScore(@RequestBody PlayerScore playerScore) {
        PlayerScore saved = leaderboardService.saveScore(playerScore);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /api/leaderboard/top5
    @GetMapping("/top5")
    public ResponseEntity<List<PlayerScore>> getTop5() {
        return ResponseEntity.ok(leaderboardService.getTop5());
    }

    // Data tidak valid (dilempar service) -> 400 dengan body JSON
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
    }
}