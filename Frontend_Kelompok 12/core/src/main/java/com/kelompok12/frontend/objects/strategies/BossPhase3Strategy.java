package com.kelompok12.frontend.objects.strategies;

import com.badlogic.gdx.math.MathUtils;
import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.ProjectileManager;

public class BossPhase3Strategy implements BossPhaseStrategy {
    private float BULLET_SPEED = 360f;
    private int BULLET_DAMAGE = 35;
    private int BULLET_COUNT = 12;
    private float SHOOT_COOLDOWN = 2.2f;
    private float CHARGE_COOLDOWN = 6f;
    private float CHARGE_SPEED = 400f;
    private final ProjectileManager projectileManager;
    private float shootTimer = 0f;
    private float chargeTimer = 0f;
    private boolean charging = false;
    private boolean chargeHit = false;
    private float chargeTargetX;
    private float chargeTargetY;
    private int CHARGE_DAMAGE = 75;

    public BossPhase3Strategy(ProjectileManager projectileManager) {
        this.projectileManager = projectileManager;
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
        if (shootTimer >= SHOOT_COOLDOWN) {
            shootRing(boss);
            shootTimer -= SHOOT_COOLDOWN;
        }
    }

    @Override
    public void updateMovement(Boss boss, Player player, float delta) {
        if (boss == null || !boss.isAlive() || player == null || !player.isAlive()) {
            return;
        }
        if (delta <= 0f) {
            return;
        }
        chargeTimer += delta;
        if (!charging && chargeTimer >= CHARGE_COOLDOWN) {
            startCharge(boss, player);
            chargeTimer -= CHARGE_COOLDOWN;
        }
        if (charging) {
            updateCharge(boss, player, delta);
        } else {
            BossPhaseStrategy.super.updateMovement(boss, player, delta);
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
            projectileManager.spawnBoss1Projectile(centerX - 5f, centerY - 5f, vx, vy, BULLET_DAMAGE);
        }
    }

    private void startCharge(Boss boss, Player player) {
        float targetCenterX = player.getX() + player.getWidth() / 2f;
        float targetCenterY = player.getY() + player.getHeight() / 2f;
        chargeTargetX = targetCenterX - boss.getWidth() / 2f;
        chargeTargetY = targetCenterY - boss.getHeight() / 2f;
        chargeTargetX = MathUtils.clamp(chargeTargetX, Boss.ARENA_MIN_X, Boss.ARENA_MAX_X - boss.getWidth());
        chargeTargetY = MathUtils.clamp(chargeTargetY, Boss.ARENA_MIN_Y, Boss.ARENA_MAX_Y - boss.getHeight());
        charging = true;
        chargeHit = false;
        AudioManager.getInstance().playSfx("boss_attack");
        boss.setAttacking(false);
        boss.setAttackTimer(0f);
        boss.setHitRegistered(false);
    }

    private void updateCharge(Boss boss, Player player, float delta) {
        float dx = chargeTargetX - boss.getX();
        float dy = chargeTargetY - boss.getY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float step = Math.min(CHARGE_SPEED * delta, distance);

        if (distance > 0f) {
            boss.setX(boss.getX() + (dx / distance) * step);
            boss.setY(boss.getY() + (dy / distance) * step);
        }
        if (!chargeHit && boss.getHitbox().overlaps(player.getHitbox())) {
            player.takeDamage(CHARGE_DAMAGE);
            chargeHit = true;
        }
        if (distance <= step) {
            charging = false;
            if (chargeHit) {
                boss.setCooldownTimer(CONTACT_COOLDOWN);
            }
        }
    }
}
