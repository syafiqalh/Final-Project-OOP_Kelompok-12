package com.kelompok12.frontend.systems;

import com.badlogic.gdx.math.MathUtils;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.observers.EventBus;

import java.util.ArrayList;
import java.util.List;

public class WaveDirector {
    private Player player;
    private ProjectileManager projectileManager;
    private List<GameObject> entities;
    private List<Enemy> enemies;

    private int maxWaves = 5;
    private int[] waveBuzzers = {10, 8, 12, 15, 0};
    private int[] waveSatgas = {0, 4, 6, 8, 0};
    private float[] waveDurations = {45f, 45f, 60f, 60f, 90f};

    private float gateX = 320f;
    private float gateOffset = 50f;
    private float topGateY = 300f;
    private float bottomGateY = 70f;
    private float minPlayerDistance = 80f;

    private float timeRemaining = 300f;
    private int currentWave;
    private int buzzersRemaining;
    private int satgasRemaining;
    private float spawnInterval;
    private float spawnTimer;
    private Boss activeBoss;

    public WaveDirector(Player player, ProjectileManager projectileManager) {
        this(player, null, null, projectileManager);
    }

    public WaveDirector(Player player, List<GameObject> entities, List<Enemy> enemies, ProjectileManager projectileManager) {
        this.player = player;
        this.entities = entities;
        this.enemies = enemies;
        this.projectileManager = projectileManager;
        startWave(1);
        EventBus.notifyTimer(timeRemaining);
    }

    public List<Enemy> update(float delta) {
        List<Enemy> spawned = new ArrayList<>();
        if (delta <= 0f || isTimeUp()) {
            return spawned;
        }

        timeRemaining = Math.max(0f, timeRemaining - delta);
        EventBus.notifyTimer(timeRemaining);

        int targetWave = getWaveFromTime(timeRemaining);
        if (targetWave != currentWave) {
            startWave(targetWave);
        }

        if (currentWave == maxWaves) {
            if (activeBoss == null) {
                activeBoss = EntityFactory.createBoss("Presiden Tiran", 350, 320, 300);
                EventBus.notifyBossHp(activeBoss.getHp(), activeBoss.getMaxHP(), 1);
                addSpawned(activeBoss, spawned);
            }
            return spawned;
        }

        int remaining = buzzersRemaining + satgasRemaining;
        if (remaining > 0) {
            spawnTimer -= delta;
            if (spawnTimer <= 0f) {
                addSpawned(spawnEnemy(remaining), spawned);
                spawnTimer += spawnInterval;
            }
        }

        return spawned;
    }

    private Enemy spawnEnemy(int remaining) {
        float x = gateX + MathUtils.random(-gateOffset, gateOffset);
        float y;
        if (MathUtils.randomBoolean()) {
            y = topGateY;
        } else {
            y = bottomGateY;
        }

        if (player != null && Math.abs(y - player.getY()) < minPlayerDistance) {
            if (y == topGateY) {
                y = bottomGateY;
            } else {
                y = topGateY;
            }
        }

        if (MathUtils.random(remaining - 1) < buzzersRemaining) {
            buzzersRemaining--;
            return EntityFactory.createBuzzer("Rakyat Biasa Terbius", 40, x, y, player);
        }
        satgasRemaining--;
        return EntityFactory.createSatgas("Satgas MBG", 70, x, y, player, projectileManager);
    }

    private void addSpawned(Enemy enemy, List<Enemy> spawned) {
        spawned.add(enemy);
        if (enemies != null) {
            enemies.add(enemy);
        }
        if (entities != null) {
            entities.add(enemy);
        }
    }

    private int getWaveFromTime(float time) {
        if (time > 255f) return 1;
        if (time > 210f) return 2;
        if (time > 150f) return 3;
        if (time > 90f) return 4;
        return 5;
    }

    private void startWave(int wave) {
        currentWave = wave;
        buzzersRemaining = waveBuzzers[wave - 1];
        satgasRemaining = waveSatgas[wave - 1];
        int total = buzzersRemaining + satgasRemaining;
        if (total > 0) {
            spawnInterval = waveDurations[wave - 1] / total;
        } else {
            spawnInterval = 0f;
        }
        spawnTimer = 0f;
        EventBus.notifyWave(currentWave, maxWaves);
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public float getTimeRemaining() {
        return timeRemaining;
    }

    public boolean isTimeUp() {
        return timeRemaining <= 0f;
    }

    public Boss getActiveBoss() {
        return activeBoss;
    }
}
