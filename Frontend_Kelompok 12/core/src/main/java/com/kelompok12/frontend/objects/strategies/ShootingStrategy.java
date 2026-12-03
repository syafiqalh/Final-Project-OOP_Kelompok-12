package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.systems.ProjectileManager;

public interface ShootingStrategy {
    void shoot(Player player, ProjectileManager projectileManager, float targetX, float targetY);
}
