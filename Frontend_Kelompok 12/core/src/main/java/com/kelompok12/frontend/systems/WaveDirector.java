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
    private int[] waveBuzzers = {24, 48, 70, 110, 0};
    private int[] waveSatgas  = {0, 16, 28, 64, 0};
    private float[] waveDurations = {45f, 45f, 60f, 90f, 60f};

    // Wave scaling: Buzzer HP, speed, damage
    private int[] buzzerHp = {40, 60, 120, 360, 720};
    private float[] buzzerSpeed = {110f, 125f, 150f, 180f, 180f};
    private int[] buzzerDamage = {10, 15, 25, 40, 60};

    // Wave scaling: Satgas HP, bullet, range
    private int[] satgasHp = {20, 40, 80, 160, 320};
    private int[] satgasDamage = {10, 15, 20, 25, 30};
    private float[] satgasCooldown = {1f, 0.5f, 0.25f, 0.2f, 0.2f};

    private float gateX = 302f;
    private float gateOffset = 40f;
    private float topGateY = 485f;
    private float bottomGateY = -60f;
    private float burstInterval = 0.5f;

    private float timeRemaining = 301f;
    private int currentWave;
    private int buzzersRemaining;
    private int satgasRemaining;
    private float baseInterval;
    private float spawnTimer;
    private int burstRemaining;
    private int currentBurstSize;
    private float burstGateY;
    private Boss activeBoss;
    private List<Enemy> pendingBossMinions = new ArrayList<>();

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
        timeRemaining = Math.max(0f, timeRemaining - delta);
        EventBus.notifyTimer(timeRemaining);

        if (timeRemaining >= 300) return spawned;
        if (delta <= 0f || isTimeUp()) {
            return spawned;
        }

        int targetWave = getWaveFromTime(timeRemaining);
        if (targetWave != currentWave) {
            startWave(targetWave);
        }

        if (currentWave == maxWaves) {
            if (activeBoss == null) {
                activeBoss = EntityFactory.createBoss("Presiden Tiran", 3000, 304f, 360f, player, projectileManager, this::summonBossBuzzer, this::summonBossSatgas);
                EventBus.notifyBossHp(activeBoss.getHp(), activeBoss.getMaxHP(), 1);
                addSpawned(activeBoss, spawned);
            }
            for (Enemy minion : pendingBossMinions) {
                addSpawned(minion, spawned);
            }
            pendingBossMinions.clear();
            return spawned;
        }

        int remaining = buzzersRemaining + satgasRemaining;
        if (remaining > 0) {
            spawnTimer -= delta;
            if (spawnTimer <= 0f) {
                if (burstRemaining <= 0) {
                    int groupSize = 1;
                    if (currentWave > 1) {
                        int burstChance = (currentWave - 1) * 20;
                        if (MathUtils.random(1, 100) <= burstChance) {
                            groupSize = MathUtils.random(2, Math.min(4, currentWave + 1));
                        }
                    }
                    if (groupSize > remaining) {
                        groupSize = remaining;
                    }

                    currentBurstSize = groupSize;
                    burstRemaining = groupSize;
                    if (MathUtils.randomBoolean()) {
                        burstGateY = topGateY;
                    } else {
                        burstGateY = bottomGateY;
                    }
                }

                addSpawned(spawnEnemy(remaining), spawned);

                burstRemaining--;
                if (burstRemaining > 0) {
                    spawnTimer += burstInterval;
                } else {
                    float restTime = currentBurstSize * baseInterval - (currentBurstSize - 1) * burstInterval;
                    if (restTime < burstInterval) {
                        restTime = burstInterval;
                    }
                    spawnTimer += restTime;
                }
            }
        }

        return spawned;
    }

    private Enemy spawnEnemy(int remaining) {
        float x = gateX + MathUtils.random(-gateOffset, gateOffset);
        // Added wave scaling lookups for Buzzer & Satgas HP, speed, damage, and discrete range tiers
        int waveIndex = currentWave - 1;

        if (MathUtils.random(remaining - 1) < buzzersRemaining) {
            buzzersRemaining--;
            return EntityFactory.createBuzzer("Rakyat Biasa Terbius", buzzerHp[waveIndex], buzzerSpeed[waveIndex], buzzerDamage[waveIndex], x, burstGateY, player);
        }
        satgasRemaining--;
        return EntityFactory.createSatgas("Satgas MBG", satgasHp[waveIndex], satgasDamage[waveIndex], satgasCooldown[waveIndex], MathUtils.random(100f, 250f), x, burstGateY, player, projectileManager);
    }

    private void summonBossBuzzer() {
        float x = gateX + MathUtils.random(-gateOffset, gateOffset);
        float y;

        if (MathUtils.randomBoolean()) {
            y = topGateY;
        } else {
            y = bottomGateY;
        }

        int waveIndex = currentWave - 1;
        Enemy buzzer = EntityFactory.createBuzzer("Rakyat Biasa Terbius", buzzerHp[waveIndex], buzzerSpeed[waveIndex], buzzerDamage[waveIndex], x, y, player);
        pendingBossMinions.add(buzzer);
    }

    private void summonBossSatgas() {
        float x = gateX + MathUtils.random(-gateOffset, gateOffset);
        float y;

        if (MathUtils.randomBoolean()) {
            y = topGateY;
        } else {
            y = bottomGateY;
        }

        int waveIndex = currentWave - 1;
        Enemy satgas = EntityFactory.createSatgas("Satgas MBG", satgasHp[waveIndex], satgasDamage[waveIndex], satgasCooldown[waveIndex], MathUtils.random(100f, 250f), x, y, player, projectileManager);
        pendingBossMinions.add(satgas);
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
        if (time > 60f) return 4;
        return 5;
    }

    private void startWave(int wave) {
        currentWave = wave;
        buzzersRemaining = waveBuzzers[wave - 1];
        satgasRemaining = waveSatgas[wave - 1];
        int total = buzzersRemaining + satgasRemaining;
        if (total > 0) {
            baseInterval = waveDurations[wave - 1] / total;
        } else {
            baseInterval = 0f;
        }
        spawnTimer = 0f;
        burstRemaining = 0;
        currentBurstSize = 0;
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
