package com.kelompok12.frontend.observers;

public interface GameObserver {
    void onPlayerHpChanged(int currentHp, int maxHp);
    void onScoreChanged(int newScore);
    void onTimerTick(float timeRemainingSeconds);
    void onWaveChanged(int currentWave, int maxWave);
    void onBossHpChanged(int currentHp, int maxHp, int phase);
    void onExpChanged(int currentExp, int maxExp, int level);
}
