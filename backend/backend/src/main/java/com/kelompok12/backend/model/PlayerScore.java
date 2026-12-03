package com.kelompok12.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "player_scores")
public class PlayerScore {

    // Dibuat server. READ_ONLY: muncul di response, diabaikan kalau dikirim client.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID id;

    @Column(nullable = false, length = 30)
    private String playerName;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private Integer waveReached;

    @Column(nullable = false)
    private Float timeRemainingSeconds;

    // Dibuat server saat disimpan.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(nullable = false, updatable = false)
    private Instant recordedAt;

    // Wajib ada untuk JPA dan Jackson.
    public PlayerScore() {
    }

    public PlayerScore(String playerName, Integer score, Integer waveReached, Float timeRemainingSeconds) {
        this.playerName = playerName;
        this.score = score;
        this.waveReached = waveReached;
        this.timeRemainingSeconds = timeRemainingSeconds;
    }

    @PrePersist
    protected void onCreate() {
        this.recordedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getWaveReached() {
        return waveReached;
    }

    public void setWaveReached(Integer waveReached) {
        this.waveReached = waveReached;
    }

    public Float getTimeRemainingSeconds() {
        return timeRemainingSeconds;
    }

    public void setTimeRemainingSeconds(Float timeRemainingSeconds) {
        this.timeRemainingSeconds = timeRemainingSeconds;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}