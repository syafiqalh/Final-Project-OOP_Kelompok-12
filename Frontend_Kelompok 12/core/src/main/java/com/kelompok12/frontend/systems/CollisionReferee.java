package com.kelompok12.frontend.systems;

import com.kelompok12.frontend.objects.entities.*;
import com.kelompok12.frontend.objects.items.EXP;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.projectiles.ProjectileType;
import com.kelompok12.frontend.upgrades.UpgradeType;

import java.util.ArrayList;
import java.util.List;

public class CollisionReferee {
    // untuk menyimpan efek lingkaran AOE sementara: {x, y, sisaWaktu}
    public static final List<float[]> aoeEffects = new ArrayList<>();
    private List<GameObject> entities;

    public void resolveCollisions(List<GameObject> entities) {
        this.entities = entities;
        for (int i = 0; i < entities.size(); i++) {
            GameObject a = entities.get(i);
            if (a == null || !a.isActive()) {
                continue;
            }

            for (int j = i + 1; j < entities.size(); j++) {
                GameObject b = entities.get(j);
                if (b == null || !b.isActive()) {
                    continue;
                }

                checkAndResolveCollision(a, b);

                if (!a.isActive()) {
                    break;
                }
            }
        }
    }

    public boolean checkAndResolveCollision(GameObject a, GameObject b) {

        if (!a.getHitbox().overlaps(b.getHitbox())) { return false; }

        // Projectile-enemy
        if (a instanceof Projectile projectile && b instanceof Enemy enemy) {
            return handleProjectileEnemyCollision(projectile, enemy);
        }
        else if (a instanceof Enemy enemy && b instanceof Projectile projectile) {
            return handleProjectileEnemyCollision(projectile, enemy);
        }

        // Projectile-player
        if (a instanceof Projectile projectile && b instanceof Player player) {
            return handleProjectilePlayerCollision(projectile, player);
        }
        else if (a instanceof Player player && b instanceof Projectile projectile) {
            return handleProjectilePlayerCollision(projectile, player);
        }

        //Player-enemy
        if (a instanceof Player player && b instanceof Enemy enemy) {
            return handlePlayerEnemyCollision(player, enemy);
        }
        else if (a instanceof Enemy enemy && b instanceof Player player) {
            return handlePlayerEnemyCollision(player, enemy);
        }


        // Player-exp
        if (a instanceof Player player && b instanceof EXP exp) {
            return handlePlayerExpCollision(player, exp);
        }
        else if (a instanceof EXP exp && b instanceof Player player) {
            return handlePlayerExpCollision(player, exp);
        }

        return false;
    }


    public boolean handleProjectileEnemyCollision(Projectile projectile, Enemy enemy) {

        if (projectile.getProjectileType() != ProjectileType.ANTIDOTE) {
            return false;
        }

        if (projectile.getHitbox().overlaps(enemy.getHitbox())) {
            int damage = projectile.getDamage();
            projectile.destroy();

            // mengecek apakah player sudah punya upgrade AOE
            boolean hasAoe = false;
            for (int i = 0; i < entities.size(); i++) {
                GameObject obj = entities.get(i);
                if (obj instanceof Player p && p.hasUpgrade(UpgradeType.AOE_BULLET)) {
                    hasAoe = true;
                    break;
                }
            }

            if (hasAoe) {
                float centerX = projectile.getX() + projectile.getWidth() / 2f;
                float centerY = projectile.getY() + projectile.getHeight() / 2f;
                float aoeRadius = 80f;
                aoeEffects.add(new float[]{centerX, centerY, 0.1f});

                int size = entities.size();
                for (int i = 0; i < size; i++) {
                    GameObject obj = entities.get(i);
                    if (obj instanceof Enemy target && target.isActive() && target.isAlive()) {
                        float targetX = target.getX() + target.getWidth() / 2f;
                        float targetY = target.getY() + target.getHeight() / 2f;
                        float dist = (float) Math.hypot(targetX - centerX, targetY - centerY);

                        if (dist <= aoeRadius) {
                            target.takeDamage(damage);
                            if (!target.isAlive()) {
                                entities.add(EntityFactory.createExp(target.getX() + 15, target.getY() + 15, 5));
                            }
                        }
                    }
                }
            } else {
                enemy.takeDamage(damage);
                if (!enemy.isAlive()) entities.add(EntityFactory.createExp(enemy.getX()+15, enemy.getY()+15, 5));
            }

            System.out.println("enemy ditembak");
            AudioManager.getInstance().playSfx("hit");

            projectile.onCollision(enemy);
            enemy.onCollision(projectile);
            return true;
        }

        return false;
    }

    public boolean handleProjectilePlayerCollision(Projectile projectile, Player player) {

        if (projectile.getProjectileType() == ProjectileType.BULLETBOSS) {
            return handleBossProjectilePlayerCollision(projectile, player);
        }
        if (projectile.getProjectileType() == ProjectileType.BULLETBOSS1) {
            return handleBoss1ProjectilePlayerCollision(projectile, player);
        }

        if (projectile.getProjectileType() != ProjectileType.BULLET) {
            return false;
        }

        if (projectile.getHitbox().overlaps(player.getHitbox())) {
            int damage = projectile.getDamage();
            projectile.destroy();
            player.takeDamage(damage);

            System.out.println("Player terkena peluru musuh. HP: " + player.getHp());
            AudioManager.getInstance().playSfx("hit");

            projectile.onCollision(player);
            player.onCollision(projectile);
            return true;
        }

        return false;
    }

    public boolean handleBossProjectilePlayerCollision(Projectile projectile, Player player) {
        if (projectile.getProjectileType() != ProjectileType.BULLETBOSS) {
            return false;
        }

        if (projectile.getHitbox().overlaps(player.getHitbox())) {
            int damage = projectile.getDamage();
            projectile.destroy();
            player.takeDamage(damage);

            System.out.println("Player terkena peluru musuh. HP: " + player.getHp());
            AudioManager.getInstance().playSfx("hit");

            projectile.onCollision(player);
            player.onCollision(projectile);
            return true;
        }

        return false;
    }

    public boolean handleBoss1ProjectilePlayerCollision(Projectile projectile, Player player) {
        if (projectile.getProjectileType() != ProjectileType.BULLETBOSS1) {
            return false;
        }

        if (projectile.getHitbox().overlaps(player.getHitbox())) {
            int damage = projectile.getDamage();
            projectile.destroy();
            player.takeDamage(damage);

            System.out.println("Player terkena peluru musuh. HP: " + player.getHp());
            AudioManager.getInstance().playSfx("hit");

            projectile.onCollision(player);
            player.onCollision(projectile);
            return true;
        }

        return false;
    }

    public boolean handlePlayerEnemyCollision(Player player, Enemy enemy) {
        if (player.hasUpgrade(UpgradeType.RAM_DASH) && enemy.getHitbox().overlaps(enemy.getHitbox()) && player.ram(enemy)) {
            enemy.takeDamage(3 * player.getDamage());
            if (!enemy.isAlive() && entities != null) {
                entities.add(EntityFactory.createExp(enemy.getX() + 15, enemy.getY() + 15, 5));
            }
            AudioManager.getInstance().playSfx("hit");
            return true;
        }

        if (enemy instanceof Buzzer || enemy instanceof Satgas || enemy instanceof Boss) {
            return false;
        }

        if (player.getHitbox().overlaps(enemy.getHitbox())) {
            player.takeDamage(1);
            return true;
        }

        return false;
    }

    public boolean handlePlayerExpCollision(Player player, EXP exp) {

        if (player.getHitbox().overlaps(exp.getHitbox())) {
            player.setExp(player.getExp() + exp.getAmount());
            AudioManager.getInstance().playSfx("exp_pickup");
            System.out.println("exp diambil: " + exp.getAmount());
            exp.destroy();
            return true;
        }
        return false;
    }

}
