package com.kelompok12.frontend.observers;

import java.util.ArrayList;
import java.util.List;

public class EventBus {
    private static final List<GameObserver> observers = new ArrayList<>();

    public static void register(GameObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public static void unregister(GameObserver observer) {
        observers.remove(observer);
    }

    public static void clear() {
        observers.clear();
    }

    public static void notifyPlayerHp(int currentHp, int maxHp) {
        for (GameObserver obs : observers) {
            obs.onPlayerHpChanged(currentHp, maxHp);
        }
    }

    public static void notifyScore(int newScore) {
        for (GameObserver obs : observers) {
            obs.onScoreChanged(newScore);
        }
    }

    public static void notifyTimer(float timeRemainingSeconds) {
        for (GameObserver obs : observers) {
            obs.onTimerTick(timeRemainingSeconds);
        }
    }

    public static void notifyWave(int currentWave, int maxWave) {
        for (GameObserver obs : observers) {
            obs.onWaveChanged(currentWave, maxWave);
        }
    }

    public static void notifyBossHp(int currentHp, int maxHp, int phase) {
        for (GameObserver obs : observers) {
            obs.onBossHpChanged(currentHp, maxHp, phase);
        }
    }

    public static void notifyExp(int currentExp, int maxExp, int level) {
        for (GameObserver obs : observers) {
            obs.onExpChanged(currentExp, maxExp, level);
        }
    }
}
