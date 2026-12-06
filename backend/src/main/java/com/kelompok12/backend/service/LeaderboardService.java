package com.kelompok12.backend.service;

import com.kelompok12.backend.model.PlayerScore;
import com.kelompok12.backend.repository.PlayerScoreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaderboardService {

    private static final String DEFAULT_PLAYER_NAME = "Anonymous";
    private static final int MAX_NAME_LENGTH = 30;
    private static final int MAX_SCORE = 1_000_000;
    private static final int MIN_WAVE = 1;
    private static final int MAX_WAVE = 5;
    private static final float MAX_TIME_SECONDS = 300f;

    private final PlayerScoreRepository playerScoreRepository;

    public LeaderboardService(PlayerScoreRepository playerScoreRepository) {
        this.playerScoreRepository = playerScoreRepository;
    }

    public PlayerScore saveScore(PlayerScore input) {
        if (input == null) {
            throw new IllegalArgumentException("Data skor tidak boleh kosong");
        }

        Integer score = input.getScore();
        Integer wave = input.getWaveReached();
        Float timeLeft = input.getTimeRemainingSeconds();

        if (score == null || score < 0 || score > MAX_SCORE) {
            throw new IllegalArgumentException("score harus antara 0 dan " + MAX_SCORE);
        }
        if (wave == null || wave < MIN_WAVE || wave > MAX_WAVE) {
            throw new IllegalArgumentException("waveReached harus antara " + MIN_WAVE + " dan " + MAX_WAVE);
        }
        if (timeLeft == null || Float.isNaN(timeLeft) || timeLeft < 0f || timeLeft > MAX_TIME_SECONDS) {
            throw new IllegalArgumentException("timeRemainingSeconds harus antara 0 dan " + (int) MAX_TIME_SECONDS);
        }

        // Objek baru dibuat dari nilai yang sudah divalidasi, jadi field lain
        // dari request (misal id) tidak ikut tersimpan.
        PlayerScore toSave = new PlayerScore(cleanName(input.getPlayerName()), score, wave, timeLeft);
        return playerScoreRepository.save(toSave);
    }

    public List<PlayerScore> getTop5() {
        return playerScoreRepository.findTop5ByOrderByScoreDescRecordedAtAsc();
    }

    private String cleanName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return DEFAULT_PLAYER_NAME;
        }
        String trimmed = rawName.trim();
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }
}