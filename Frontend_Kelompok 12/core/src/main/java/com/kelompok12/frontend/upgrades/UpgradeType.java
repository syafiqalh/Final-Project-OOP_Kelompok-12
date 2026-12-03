package com.kelompok12.frontend.upgrades;

import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.strategies.MultiShotStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum UpgradeType {
    DAMAGE_UP("Damage", "+5 Projectile Damage"),
    SPEED_UP("Speed", "+2- Movement Speed"),
    MAX_HP_UP("Max HP", "+20 Max HP & heal"),
    MULTI_SHOT("Multishot", "+1 Extra projectiles");

    private final String displayName;
    private final String description;

    UpgradeType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public void apply(Player player) {
        if (player == null) {
            return;
        }

        switch (this) {
            case DAMAGE_UP:
                player.setDamage(player.getDamage() + 5);
                break;
            case SPEED_UP:
                player.setSpeed(player.getSpeed() + 20f);
                break;
            case MAX_HP_UP:
                int newMaxHp = player.getMaxHp() + 20;
                player.setMaxHp(newMaxHp);
                player.setHp(newMaxHp);
                break;
            case MULTI_SHOT:
                if (player.getShootingStrategy() instanceof MultiShotStrategy multiShot) {
                    multiShot.addProjectile();
                } else {
                    player.setShootingStrategy(new MultiShotStrategy());
                }
                break;
        }
    }

    public static List<UpgradeType> getRandomOptions(int count) {
        List<UpgradeType> available = new ArrayList<>();
        for (UpgradeType option : UpgradeType.values()) {
            available.add(option);
        }

        Collections.shuffle(available);
        int limit = Math.max(0, Math.min(count, available.size()));
        return new ArrayList<>(available.subList(0, limit));
    }
}
