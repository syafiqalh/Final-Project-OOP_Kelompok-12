package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.AudioManager;

public interface BossPhaseStrategy {
    float FRAME_DURATION = 1f / 12f;
    int HIT_FRAME = 2;
    int TOTAL_FRAMES = 3;
    int CONTACT_DAMAGE = 70;
    float CONTACT_COOLDOWN = 0.75f;

    void update(Boss boss, Player player, float delta);

    default void updateMovement(Boss boss, Player player, float delta) {
        if (boss == null || !boss.isAlive() || player == null || !player.isAlive()) {
            if (boss != null) {
                boss.setAttacking(false);
            }
            return;
        }

        if (delta <= 0f) {
            return;
        }

        updateAttack(boss, player, delta);

        if (!boss.isAttacking()) {
            move(boss, player, delta);
        }
    }

    default void move(Boss boss, Player target, float delta) {
        if (boss.getHitbox().overlaps(target.getHitbox())) {
            return;
        }

        float bossX = boss.getX() + boss.getWidth() / 2f;
        float bossY = boss.getY() + boss.getHeight() / 2f;
        float targetX = target.getX() + target.getWidth() / 2f;
        float targetY = target.getY() + target.getHeight() / 2f;
        float dx = targetX - bossX;
        float dy = targetY - bossY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0f) {
            return;
        }

        float step = Math.min(boss.getSpeed() * delta, distance);
        boss.setX(boss.getX() + (dx / distance) * step);
        boss.setY(boss.getY() + (dy / distance) * step);
    }

    private void updateAttack(Boss boss, Player player, float delta) {
        if (boss.getCooldownTimer() > 0f) {
            boss.setCooldownTimer(Math.max(0f, boss.getCooldownTimer() - delta));
        }

        if (!boss.isAttacking()) {
            if (boss.getCooldownTimer() > 0f || !inRange(boss, player)) {
                return;
            }

            boss.setAttacking(true);
            boss.setAttackTimer(0f);
            boss.setHitRegistered(false);
            AudioManager.getInstance().playSfx("boss_attack");
        }

        boss.setAttackTimer(boss.getAttackTimer() + delta);

        int currentFrame = Math.min((int) (boss.getAttackTimer() / FRAME_DURATION), TOTAL_FRAMES - 1);

        if (currentFrame >= HIT_FRAME && !boss.isHitRegistered()) {
            boss.setHitRegistered(true);

            if (inRange(boss, player)) {
                player.takeDamage(CONTACT_DAMAGE);
                System.out.println("Player mengenai boss. HP: " + player.getHp());
            }
        }

        if (boss.getAttackTimer() >= TOTAL_FRAMES * FRAME_DURATION) {
            boss.setAttacking(false);
            boss.setCooldownTimer(CONTACT_COOLDOWN);
        }
    }

    private boolean inRange(Boss boss, Player player) {
        return boss.getHitbox().overlaps(player.getHitbox());
    }
}
