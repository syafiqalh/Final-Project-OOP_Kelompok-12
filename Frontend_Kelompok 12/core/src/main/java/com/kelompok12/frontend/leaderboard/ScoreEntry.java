package com.kelompok12.frontend.leaderboard;

public class ScoreEntry {
    private String playerName;
    private int score;
    private int waveReached;
    private float timeRemainingSeconds;

    public ScoreEntry() {
    }

    public ScoreEntry(String playerName, int score, int waveReached, float timeRemainingSeconds) {
        this.playerName = playerName;
        this.score = score;
        this.waveReached = waveReached;
        this.timeRemainingSeconds = timeRemainingSeconds;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getWaveReached() {
        return waveReached;
    }

    public void setWaveReached(int waveReached) {
        this.waveReached = waveReached;
    }

    public float getTimeRemainingSeconds() {
        return timeRemainingSeconds;
    }

    public void setTimeRemainingSeconds(float timeRemainingSeconds) {
        this.timeRemainingSeconds = timeRemainingSeconds;
    }

    public String toJson() {
        String safeName = (playerName == null || playerName.isBlank()) ? "Anonymous" : playerName.trim();
        String escapedName = safeName.replace("\\", "\\\\").replace("\"", "\\\"");
        return String.format(
            java.util.Locale.US,
            "{\"playerName\":\"%s\",\"score\":%d,\"waveReached\":%d,\"timeRemainingSeconds\":%.2f}",
            escapedName,
            score,
            waveReached,
            timeRemainingSeconds
        );
    }
}
