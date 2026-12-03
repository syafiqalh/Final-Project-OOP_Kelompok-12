package com.kelompok12.frontend.objects.strategies;

import com.kelompok12.frontend.objects.entities.Enemy;
import com.kelompok12.frontend.objects.entities.Player;

public interface EnemyStrategy {
    void update(Enemy enemy, Player player, float delta);

    default boolean isAttacking() {
        return false;
    }

    default float getAttackTime() {
        return 0f;
    }
}
