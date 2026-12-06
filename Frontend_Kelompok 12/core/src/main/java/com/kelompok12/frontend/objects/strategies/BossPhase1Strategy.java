package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.ProjectileManager;

public class BossPhase1Strategy implements BossPhaseStrategy {
    private float BULLET_SPEED = 260f;
    private int BULLET_DAMAGE = 12;
    private int BULLET_COUNT = 8;
    private float SHOOT_COOLDOWN = 3.5f;
    private float SUMMON_COOLDOWN = 8f;
    private int SUMMON_COUNT = 3;
    private final ProjectileManager projectileManager;
    private final Runnable summonBuzzer;
    private float shootTimer = 0f;
    private float summonTimer = 0f;

    public BossPhase1Strategy(ProjectileManager projectileManager, Runnable summonBuzzer) {
        this.projectileManager = projectileManager;
        this.summonBuzzer = summonBuzzer;
    }

    @Override
    public void update(Boss boss, Player player, float delta) {
        if (boss == null || !boss.isAlive() || player == null || !player.isAlive()) {
            return;
        }
        if (delta <= 0f) {
            return;
        }
        shootTimer += delta;
        summonTimer += delta;
        if (shootTimer >= SHOOT_COOLDOWN) {
            shootRing(boss);
            shootTimer -= SHOOT_COOLDOWN;
        }
        if (summonTimer >= SUMMON_COOLDOWN) {
            summonBuzzers();
            summonTimer -= SUMMON_COOLDOWN;
        }
    }

    private void shootRing(Boss boss) {
        AudioManager.getInstance().playSfx("boss_attack");
        float centerX = boss.getX() + boss.getWidth() / 2f;
        float centerY = boss.getY() + boss.getHeight() / 2f;
        float angleStep = 360f / BULLET_COUNT;
        for (int i = 0; i < BULLET_COUNT; i++) {
            float angle = i * angleStep;
            float rad = (float) Math.toRadians(angle);
            float vx = (float) Math.cos(rad) * BULLET_SPEED;
            float vy = (float) Math.sin(rad) * BULLET_SPEED;
            projectileManager.spawnEnemyProjectile(
                centerX - 10f, centerY - 10f, vx, vy, BULLET_DAMAGE, false);
        }
    }

    private void summonBuzzers() {
        for (int i = 0; i < SUMMON_COUNT; i++) {
            summonBuzzer.run();
        }
    }
}
