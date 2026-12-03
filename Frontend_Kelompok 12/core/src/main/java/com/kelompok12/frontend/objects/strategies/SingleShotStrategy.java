package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.ProjectileManager;

public class SingleShotStrategy implements ShootingStrategy {
    private static float BULLET_SPEED = 400f;

    @Override
    public void shoot(Player player, ProjectileManager projectileManager, float targetX, float targetY) {
        if (player == null || projectileManager == null) {
            return;
        }

        float centerX = player.getX() + (player.getWidth() / 2f);
        float centerY = player.getY() + (player.getHeight() / 2f);

        float dirX = targetX - centerX;
        float dirY = targetY - centerY;
        float length = (float) Math.hypot(dirX, dirY);

        if (length > 0f) {
            dirX /= length;
            dirY /= length;
        } else {
            dirX = 1f;
            dirY = 0f;
        }

        float vx = dirX * BULLET_SPEED;
        float vy = dirY * BULLET_SPEED;

        float spawnX = centerX - 8f;
        float spawnY = centerY - 8f;

        projectileManager.spawnPlayerProjectile(spawnX, spawnY, vx, vy, player.getDamage());
    }
}
