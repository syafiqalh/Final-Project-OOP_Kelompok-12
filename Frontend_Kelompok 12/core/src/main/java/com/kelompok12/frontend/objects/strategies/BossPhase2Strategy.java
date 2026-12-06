package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.ProjectileManager;

public class BossPhase2Strategy implements BossPhaseStrategy {
    private float BULLET_SPEED = 320f;
    private int BULLET_DAMAGE = 20;
    private float BULLET_OFFSET = 7f;
    private float SHOOT_COOLDOWN = 3f;
    private float SUMMON_COOLDOWN = 10f;
    private int SUMMON_COUNT = 2;
    private final ProjectileManager projectileManager;
    private final Runnable summonSatgas;
    private float shootTimer = 0f;
    private float summonTimer = 0f;

    public BossPhase2Strategy(ProjectileManager projectileManager, Runnable summonSatgas) {
        this.projectileManager = projectileManager;
        this.summonSatgas = summonSatgas;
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
            shootDual(boss, player);
            shootTimer -= SHOOT_COOLDOWN;
        }
        if (summonTimer >= SUMMON_COOLDOWN) {
            summonSatgasUnits();
            summonTimer -= SUMMON_COOLDOWN;
        }
    }

    private void shootDual(Boss boss, Player player) {
        float bossX = boss.getX() + boss.getWidth() / 2f;
        float bossY = boss.getY() + boss.getHeight() / 2f;
        float targetX = player.getX() + player.getWidth() / 2f;
        float targetY = player.getY() + player.getHeight() / 2f;
        float dx = targetX - bossX;
        float dy = targetY - bossY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0f) {
            return;
        }

        float directionX = dx / distance;
        float directionY = dy / distance;
        float vx = directionX * BULLET_SPEED;
        float vy = directionY * BULLET_SPEED;
        float offsetX = -directionY * BULLET_OFFSET;
        float offsetY = directionX * BULLET_OFFSET;
        float spawnX = bossX - 5f;
        float spawnY = bossY - 5f;
        AudioManager.getInstance().playSfx("boss_attack");
        projectileManager.spawnBossProjectile(spawnX + offsetX, spawnY + offsetY, vx, vy, BULLET_DAMAGE);
        projectileManager.spawnBossProjectile(spawnX - offsetX, spawnY - offsetY, vx, vy, BULLET_DAMAGE);
    }

    private void summonSatgasUnits() {
        for (int i = 0; i < SUMMON_COUNT; i++) {
            summonSatgas.run();
        }
    }
}
