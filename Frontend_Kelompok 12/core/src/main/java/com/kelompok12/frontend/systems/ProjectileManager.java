package com.kelompok12.frontend.systems;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.projectiles.ProjectileType;

import java.util.*;

public class ProjectileManager {
    // Object Pool Pattern
    private Queue<Projectile> playerProjectilePool;
    private Queue<Projectile> enemyProjectilePool;
    private Queue<Projectile> bossProjectilePool;
    private Queue<Projectile> bossProjectile1Pool;
    private List<GameObject> entities;

    private List<Projectile> activePlayerProjectiles;
    private List<Projectile> activeEnemyProjectiles;
    private List<Projectile> activeBossProjectiles;
    private List<Projectile> activeBoss1Projectiles;

    public ProjectileManager() {
        playerProjectilePool = new LinkedList<>();
        enemyProjectilePool = new LinkedList<>();
        bossProjectilePool = new LinkedList<>();
        bossProjectile1Pool = new LinkedList<>();
        activePlayerProjectiles = new ArrayList<>();
        activeEnemyProjectiles = new ArrayList<>();
        activeBossProjectiles = new ArrayList<>();
        activeBoss1Projectiles = new ArrayList<>();
    }

    public Projectile spawnPlayerProjectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile;
        if (!playerProjectilePool.isEmpty()) {
            projectile = playerProjectilePool.poll();
            projectile.init(x, y, vx, vy, ProjectileType.ANTIDOTE, damage);
        } else {
            projectile = EntityFactory.createPlayerProjectile(x, y, vx, vy, damage);
            projectile.init(x, y, vx, vy, ProjectileType.ANTIDOTE, damage);
        }
        activePlayerProjectiles.add(projectile);
        AudioManager.getInstance().playSfx("shoot");
        return projectile;
    }

    public Projectile spawnEnemyProjectile(float x, float y, float vx, float vy, int damage) {
        return spawnEnemyProjectile(x, y, vx, vy, damage, true);
    }

    public Projectile spawnEnemyProjectile(
        float x, float y, float vx, float vy, int damage, boolean playRangedSound
    ) {
        Projectile projectile;
        if (!enemyProjectilePool.isEmpty()) {
            projectile = enemyProjectilePool.poll();
            projectile.init(x, y, vx, vy, ProjectileType.BULLET, damage);
        } else {
            projectile = EntityFactory.createEnemyProjectile(x, y, vx, vy, damage);
            projectile.init(x, y, vx, vy, ProjectileType.BULLET, damage);
        }
        activeEnemyProjectiles.add(projectile);
        if (playRangedSound) {
            AudioManager.getInstance().playSfx("enemy_ranged");
        }
        return projectile;
    }

    public Projectile spawnBossProjectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile;
        if (!bossProjectilePool.isEmpty()) {
            projectile = bossProjectilePool.poll();
            projectile.init(x, y, vx, vy, ProjectileType.BULLETBOSS, damage);
        } else {
            projectile = EntityFactory.createBossProjectile(x, y, vx, vy, damage);
            projectile.init(x, y, vx, vy, ProjectileType.BULLETBOSS, damage);
        }
        activeBossProjectiles.add(projectile);
        return projectile;
    }

    public Projectile spawnBoss1Projectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile;
        if (!bossProjectile1Pool.isEmpty()) {
            projectile = bossProjectile1Pool.poll();
            projectile.init(x, y, vx, vy, ProjectileType.BULLETBOSS1, damage);
        } else {
            projectile = EntityFactory.createBoss1Projectile(x, y, vx, vy, damage);
            projectile.init(x, y, vx, vy, ProjectileType.BULLETBOSS1, damage);
        }
        activeBoss1Projectiles.add(projectile);
        return projectile;
    }

    public void update(float delta, float screenWidth, float screenHeight) {
        Iterator<Projectile> playerIt = activePlayerProjectiles.iterator();
        while (playerIt.hasNext()) {
            Projectile projectile = playerIt.next();
            projectile.update(delta);
            if (projectile.isOffScreen(screenWidth, screenHeight) || !projectile.isActive()) {
                projectile.destroy();
                playerIt.remove();
                playerProjectilePool.offer(projectile);
            }
        }

        Iterator<Projectile> enemyIt = activeEnemyProjectiles.iterator();
        while (enemyIt.hasNext()) {
            Projectile projectile = enemyIt.next();
            projectile.update(delta);
            if (projectile.isOffScreen(screenWidth, screenHeight) || !projectile.isActive()) {
                projectile.destroy();
                enemyIt.remove();
                enemyProjectilePool.offer(projectile);
            }
        }

        Iterator<Projectile> bossIt = activeBossProjectiles.iterator();
        while (bossIt.hasNext()) {
            Projectile projectile = bossIt.next();
            projectile.update(delta);
            if (projectile.isOffScreen(screenWidth, screenHeight) || !projectile.isActive()) {
                projectile.destroy();
                bossIt.remove();
                bossProjectilePool.offer(projectile);
            }
        }

        Iterator<Projectile> boss1It = activeBoss1Projectiles.iterator();
        while (boss1It.hasNext()) {
            Projectile projectile = boss1It.next();
            projectile.update(delta);
            if (projectile.isOffScreen(screenWidth, screenHeight) || !projectile.isActive()) {
                projectile.destroy();
                boss1It.remove();
                bossProjectile1Pool.offer(projectile);
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        for (Projectile p : activePlayerProjectiles) {
            if (p.isActive()) p.render(shapeRenderer);
        }
        for (Projectile p : activeEnemyProjectiles) {
            if (p.isActive()) p.render(shapeRenderer);
        }
        for (Projectile p : activeBossProjectiles) {
            if (p.isActive()) p.render(shapeRenderer);
        }
        for (Projectile p : activeBoss1Projectiles) {
            if (p.isActive()) p.render(shapeRenderer);
        }
    }

    public void render(SpriteBatch batch) {
        for (Projectile p : activePlayerProjectiles) {
            if (p.isActive()) p.render(batch);
        }
        for (Projectile p : activeEnemyProjectiles) {
            if (p.isActive()) p.render(batch);
        }
        for (Projectile p : activeBossProjectiles) {
            if (p.isActive()) p.render(batch);
        }
        for (Projectile p : activeBoss1Projectiles) {
            if (p.isActive()) p.render(batch);
        }
    }

    public void clearPlayerProjectiles() {
        Iterator<Projectile> it = activePlayerProjectiles.iterator();
        while (it.hasNext()) {
            Projectile projectile = it.next();
            projectile.destroy();
            it.remove();
            playerProjectilePool.offer(projectile);
        }
    }

    public void clearEnemyProjectiles() {
        Iterator<Projectile> it = activeEnemyProjectiles.iterator();
        while (it.hasNext()) {
            Projectile projectile = it.next();
            projectile.destroy();
            it.remove();
            enemyProjectilePool.offer(projectile);
        }
    }

    public void clearBossProjectiles() {
        Iterator<Projectile> it = activeBossProjectiles.iterator();
        while (it.hasNext()) {
            Projectile projectile = it.next();
            projectile.destroy();
            it.remove();
            bossProjectilePool.offer(projectile);
        }
    }

    public void clearBoss1Projectiles() {
        Iterator<Projectile> it = activeBoss1Projectiles.iterator();
        while (it.hasNext()) {
            Projectile projectile = it.next();
            projectile.destroy();
            it.remove();
            bossProjectile1Pool.offer(projectile);
        }
    }

    public List<Projectile> getActivePlayerProjectiles() { return activePlayerProjectiles; }
    public List<Projectile> getActiveEnemyProjectiles() { return activeEnemyProjectiles; }
    public List<Projectile> getActiveBossProjectiles() { return activeBossProjectiles; }
    public List<Projectile> getActiveBoss1Projectiles() { return activeBoss1Projectiles; }
    public int getPlayerPoolSize() { return playerProjectilePool.size(); }
    public int getEnemyPoolSize() { return enemyProjectilePool.size(); }
    public int getBossPoolSize() { return bossProjectilePool.size(); }
    public int getBoss1PoolSize() { return bossProjectile1Pool.size(); }
    public List<GameObject> getEntities() { return entities; }
    public void setEntities(List<GameObject> entities) { this.entities = entities; }
}
