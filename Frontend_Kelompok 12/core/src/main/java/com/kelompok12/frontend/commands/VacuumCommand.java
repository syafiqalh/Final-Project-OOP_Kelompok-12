package com.kelompok12.frontend.commands;

import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.items.EXP;
import com.kelompok12.frontend.systems.ProjectileManager;

import java.util.List;

public class VacuumCommand implements Command {
    private List<GameObject> entities;

    public void setEntities(List<GameObject> entities) {
        this.entities = entities;
    }

    @Override
    public void execute(Player player, ProjectileManager projectileManager) {
        if (player == null || !player.isActive() || entities == null || !player.triggerVacuum()) {
            return;
        }

        // menarik semua XP yang masih aktif ke arah player
        for (int i = 0; i < entities.size(); i++) {
            GameObject obj = entities.get(i);
            if (obj instanceof EXP exp && exp.isActive()) {
                exp.attractTo(player);
            }
        }
    }
}
