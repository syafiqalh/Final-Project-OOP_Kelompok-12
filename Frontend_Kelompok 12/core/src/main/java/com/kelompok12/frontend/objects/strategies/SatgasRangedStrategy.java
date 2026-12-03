package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.ProjectileManager;

public class SatgasRangedStrategy implements EnemyStrategy {
    private static final float FRAME_DURATION = 1f / 12f;
    private static final int HIT_FRAME = 1;
    private static final int TOTAL_FRAMES = 2;
    private static final float STOP_DISTANCE = 250f;
    private static final float BULLET_SPEED = 260f;

    private final int damage;
    private final float cooldownDuration;
    private final float stopDistance;
    private final ProjectileManager projectileManager;

    private float attackTimer = 0f;
    private float cooldownTimer = 0f;
    private boolean attacking = false;
    private boolean hitRegistered = false;

    public SatgasRangedStrategy(int damage, float cooldownDuration, ProjectileManager projectileManager) {
        this(damage, cooldownDuration, STOP_DISTANCE, projectileManager);
    }

    // Added overload to support short/medium/long range tiers per Satgas
    public SatgasRangedStrategy(int damage, float cooldownDuration, float stopDistance, ProjectileManager projectileManager) {
        this.damage = damage;
        this.cooldownDuration = cooldownDuration;
        this.stopDistance = stopDistance;
        this.projectileManager = projectileManager;
    }

    @Override
    public void update(Enemy enemy, Player player, float delta) {
        if (enemy == null || !enemy.isAlive() || player == null || !player.isAlive()) {
            attacking = false;
            return;
        }

        if (delta <= 0f) {
            return;
        }

        updateAttack(enemy, player, delta);

        if (!attacking) {
            move(enemy, player, delta);
        }
    }

    private void move(Enemy entity, Player target, float delta) {
        float entityX = entity.getX() + entity.getWidth() / 2f;
        float entityY = entity.getY() + entity.getHeight() / 2f;
        float targetX = target.getX() + target.getWidth() / 2f;
        float targetY = target.getY() + target.getHeight() / 2f;
        float dx = targetX - entityX;
        float dy = targetY - entityY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= stopDistance + 0.01f) {
            return;
        }

        float step = Math.min(entity.getSpeed() * delta, distance - stopDistance);
        entity.setX(entity.getX() + (dx / distance) * step);
        entity.setY(entity.getY() + (dy / distance) * step);
    }

    private void updateAttack(Enemy enemy, Player player, float delta) {
        if (cooldownTimer > 0f) {
            cooldownTimer = Math.max(0f, cooldownTimer - delta);
        }

        if (!attacking) {
            if (cooldownTimer > 0f || !inRange(enemy, player)) {
                return;
            }

            attacking = true;
            attackTimer = 0f;
            hitRegistered = false;
            cooldownTimer = cooldownDuration;
        }

        attackTimer += delta;

        int currentFrame = Math.min((int) (attackTimer / FRAME_DURATION), TOTAL_FRAMES - 1);

        if (currentFrame >= HIT_FRAME && !hitRegistered) {
            hitRegistered = true;
            shoot(enemy, player);
        }

        if (attackTimer >= TOTAL_FRAMES * FRAME_DURATION) {
            attacking = false;
        }
    }

    private void shoot(Enemy enemy, Player player) {
        float entityX = enemy.getX() + enemy.getWidth() / 2f;
        float entityY = enemy.getY() + enemy.getHeight() / 2f;
        float targetX = player.getX() + player.getWidth() / 2f;
        float targetY = player.getY() + player.getHeight() / 2f;

        float dx = targetX - entityX;
        float dy = targetY - entityY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0f) {
            dx = 1f;
            dy = 0f;
            distance = 1f;
        }

        float vx = (dx / distance) * BULLET_SPEED;
        float vy = (dy / distance) * BULLET_SPEED;

        float spawnX = entityX - 5f;
        float spawnY = entityY - 5f;

        projectileManager.spawnEnemyProjectile(spawnX, spawnY, vx, vy, damage);
    }

    private boolean inRange(Enemy enemy, Player player) {
        float entityX = enemy.getX() + enemy.getWidth() / 2f;
        float entityY = enemy.getY() + enemy.getHeight() / 2f;
        float targetX = player.getX() + player.getWidth() / 2f;
        float targetY = player.getY() + player.getHeight() / 2f;
        float dx = targetX - entityX;
        float dy = targetY - entityY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        return distance <= stopDistance + 0.01f;
    }

    @Override
    public boolean isAttacking() {
        return attacking;
    }

    @Override
    public float getAttackTime() {
        return attackTimer;
    }
}
