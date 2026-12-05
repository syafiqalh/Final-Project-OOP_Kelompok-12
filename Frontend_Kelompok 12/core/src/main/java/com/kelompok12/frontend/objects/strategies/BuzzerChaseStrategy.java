package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.AudioManager;

public class BuzzerChaseStrategy implements EnemyStrategy {
    private static final float FRAME_DURATION = 1f / 12f;
    private static final int HIT_FRAME = 2;
    private static final int TOTAL_FRAMES = 3;
    private final int damage;
    private final float cooldownDuration;
    private float attackTimer = 0f;
    private float cooldownTimer = 0f;
    private boolean attacking = false;
    private boolean hitRegistered = false;

    public BuzzerChaseStrategy(int damage, float cooldownDuration) {
        this.damage = damage;
        this.cooldownDuration = cooldownDuration;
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
        if (entity.getHitbox().overlaps(target.getHitbox())) {
            return;
        }

        float entityX = entity.getX() + entity.getWidth() / 2f;
        float entityY = entity.getY() + entity.getHeight() / 2f;
        float targetX = target.getX() + target.getWidth() / 2f;
        float targetY = target.getY() + target.getHeight() / 2f;
        float dx = targetX - entityX;
        float dy = targetY - entityY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0f) {
            return;
        }

        float step = Math.min(entity.getSpeed() * delta, distance);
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
        }

        attackTimer += delta;

        int currentFrame = Math.min((int) (attackTimer / FRAME_DURATION), TOTAL_FRAMES - 1);

        if (currentFrame >= HIT_FRAME && !hitRegistered) {
            hitRegistered = true;

            if (inRange(enemy, player)) {
                player.takeDamage(damage);
                AudioManager.getInstance().playSfx("enemy_melee");
                System.out.println("Buzzer memukul. HP: " + player.getHp());
            }
        }

        if (attackTimer >= TOTAL_FRAMES * FRAME_DURATION) {
            attacking = false;
            cooldownTimer = cooldownDuration;
        }
    }

    private boolean inRange(Enemy enemy, Player player) {
        return enemy.getHitbox().overlaps(player.getHitbox());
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
