package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.ProjectileManager;

public class MultiShotStrategy implements ShootingStrategy {
    private static final float BULLET_SPEED = 400f;

    private int projectileCount;
    private float angleStepDegrees;

    public MultiShotStrategy() {
        this(2, 10f);
    }

    public MultiShotStrategy(int projectileCount, float angleStepDegrees) {
        this.projectileCount = Math.max(1, projectileCount);
        this.angleStepDegrees = angleStepDegrees;
    }

    public int getProjectileCount() {
        return projectileCount;
    }

    public void addProjectile() {
        projectileCount++;
    }

    @Override
    public void shoot(Player player, ProjectileManager projectileManager, float targetX, float targetY) {
        if (player == null || projectileManager == null) {
            return;
        }

        float centerX = player.getX() + (player.getWidth() / 2f);
        float centerY = player.getY() + (player.getHeight() / 2f);

        float dirX = targetX - centerX;
        float dirY = targetY - centerY;

        float baseAngle;
        if (dirX == 0f && dirY == 0f) {
            baseAngle = 0f;
        } else {
            baseAngle = (float) Math.atan2(dirY, dirX);
        }

        float step = (float) Math.toRadians(angleStepDegrees);
        float startAngle = baseAngle - (step * (projectileCount - 1) / 2f);

        float spawnX = centerX - 8f;
        float spawnY = centerY - 8f;

        for (int i = 0; i < projectileCount; i++) {
            float angle = startAngle + (i * step);
            float vx = (float) Math.cos(angle) * BULLET_SPEED;
            float vy = (float) Math.sin(angle) * BULLET_SPEED;
            projectileManager.spawnPlayerProjectile(spawnX, spawnY, vx, vy, player.getDamage());
        }
    }
}
