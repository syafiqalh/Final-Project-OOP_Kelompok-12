package com.kelompok12.frontend.upgrades;

import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.strategies.MultiShotStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum UpgradeType {
    DAMAGE_UP("Damage", "+10 Damage", false, 1),
    SPEED_UP("Speed", "+20 Movement Speed", false, 1),
    MAX_HP_UP("Max HP", "+20 Max HP & heal", false, 1),
    REGENERATION("Regeneration", "regenerate health", true, 3),
    VACUUM("EXP Vacuum", "press X to attract all samples (10s cooldown)", true, 1),
    MULTI_SHOT("Multishot", "Extra projectile", false, 3),
    RAM_DASH("Ram Dash", "cure enemies with your dash", true, 4),
    AOE_BULLET("AOE Antidote", "antidsotes cure enemies in an area", true, 5);

    private final String displayName;
    private final String description;
    private final boolean unique;
    private int availableOnLvl;

    UpgradeType(String displayName, String description, boolean unique, int availableOnLvl) {
        this.displayName = displayName;
        this.description = description;
        this.unique = unique;
        this.availableOnLvl = availableOnLvl;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    // Getters for upgrade gating & uniqueness checks
    public boolean isUnique() {
        return unique;
    }

    public int getAvailableOnLvl() {
        return availableOnLvl;
    }

    public void apply(Player player) {
        if (player == null) {
            return;
        }

        switch (this) {
            case DAMAGE_UP:
                player.setDamage(player.getDamage() + 10);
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
            case REGENERATION:
                // Passive regeneration runs in Player.update() once unlocked
                break;
            case RAM_DASH:
                // Dash enemy damage runs in CollisionReferee.handlePlayerEnemyCollision() once unlocked
                break;
            case AOE_BULLET:
                // Efek AOE dicek di CollisionReferee saat peluru mengenai musuh
                break;
            case VACUUM:
                // Vacuum ability and 10s cooldown run in VacuumCommand/Player when X is pressed
                break;
        }

        // Save unique upgrades on player so they cannot appear again
        if (unique) {
            player.unlockUpgrade(this);
        }
    }

    public static List<UpgradeType> getRandomOptions(Player player, int currentLevel, int count) {
        List<UpgradeType> uniqueAvailable = new ArrayList<>();
        List<UpgradeType> normalAvailable = new ArrayList<>();

        for (UpgradeType option : UpgradeType.values()) {
            if (currentLevel < option.availableOnLvl) {
                continue;
            }
            if (option.unique) {
                if (player == null || !player.hasUpgrade(option)) {
                    uniqueAvailable.add(option);
                }
            } else {
                normalAvailable.add(option);
            }
        }

        Collections.shuffle(uniqueAvailable);
        Collections.shuffle(normalAvailable);

        List<UpgradeType> result = new ArrayList<>();

        // unpicked unique upgrades appear first
        int uniqueCount = Math.min(count, uniqueAvailable.size());
        result.addAll(uniqueAvailable.subList(0, uniqueCount));

        // Fill remaining slots with random normal upgrades
        int sisa = Math.min(count - result.size(), normalAvailable.size());
        result.addAll(normalAvailable.subList(0, sisa));

        Collections.shuffle(result);
        return result;
    }
}
