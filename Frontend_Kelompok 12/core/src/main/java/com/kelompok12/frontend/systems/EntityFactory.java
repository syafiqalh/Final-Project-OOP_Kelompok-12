package com.kelompok12.frontend.systems;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.objects.items.EXP;
import com.kelompok12.frontend.objects.entities.Player;
import com.kelompok12.frontend.objects.entities.Boss;
import com.kelompok12.frontend.objects.entities.Buzzer;
import com.kelompok12.frontend.objects.entities.Satgas;
import com.kelompok12.frontend.objects.strategies.*;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.projectiles.ProjectileType;

public class EntityFactory {

    public static Player createPlayer(float x, float y) {
        Player player = new Player(x, y);
        TextureRegion idleSprite = AssetManager.getInstance().getTextureRegion("player_down");
        if (idleSprite != null) {
            player.setSprite(idleSprite);
        }
        player.setSpriteSize(52f, 52f); // Proporsi 1:1 sesuai tile 360x364
        return player;
    }

    public static Buzzer createBuzzer(float x, float y, Player target) {
        return createBuzzer("Rakyat Biasa Terbius", 40, x, y, target);
    }

    public static Buzzer createBuzzer(String name, int hp, float x, float y, Player target) {
        return createBuzzer(name, hp, 110f, 10, x, y, target);
    }

    public static Buzzer createBuzzer(String name, int hp, float speed, int damage, float x, float y, Player target) {
        BuzzerChaseStrategy strategy = new BuzzerChaseStrategy(damage, 0.75f);
        Buzzer buzzer = new Buzzer(name, hp, x, y, target, strategy);
        buzzer.setSpeed(speed);
        TextureRegion idleSprite = AssetManager.getInstance().getTextureRegion("buzzer_down");
        buzzer.setSprite(idleSprite);
        return buzzer;
    }

    public static Satgas createSatgas(float x, float y, Player target, ProjectileManager projectileManager) {
        return createSatgas("Satgas MBG", 70, x, y, target, projectileManager);
    }

    public static Satgas createSatgas(String name, int hp, float x, float y, Player target, ProjectileManager projectileManager) {
        return createSatgas(name, hp, 12, 250f, x, y, target, projectileManager);
    }

    public static Satgas createSatgas(String name, int hp, int damage, float range, float x, float y, Player target, ProjectileManager projectileManager) {
        return createSatgas(name, hp, damage, 2.5f, range, x, y, target, projectileManager);
    }

    public static Satgas createSatgas(String name, int hp, int damage, float cooldown, float range, float x, float y, Player target, ProjectileManager projectileManager) {
        SatgasRangedStrategy strategy = new SatgasRangedStrategy(damage, cooldown, range, projectileManager);
        Satgas satgas = new Satgas(name, hp, x, y, target, strategy);
        TextureRegion idleSprite = AssetManager.getInstance().getTextureRegion("satgas_down");
        satgas.setSprite(idleSprite);
        return satgas;
    }

    public static Boss createBoss(float x, float y, Player target, ProjectileManager projectileManager, Runnable summonBuzzer, Runnable summonSatgas) {
        return createBoss("Presiden Tiran", 10000, x, y, target, projectileManager, summonBuzzer, summonSatgas);
    }

    public static Boss createBoss(String name, int hp, float x, float y, Player target, ProjectileManager projectileManager, Runnable summonBuzzer, Runnable summonSatgas) {
        BossPhase1Strategy strategy = new BossPhase1Strategy(projectileManager, summonBuzzer);
        BossPhase2Strategy phase2Strategy = new BossPhase2Strategy(projectileManager, summonSatgas);
        BossPhase3Strategy phase3Strategy = new BossPhase3Strategy(projectileManager);
        Boss boss = new Boss(name, hp, x, y, target, strategy);
        boss.setPhase2Strategy(phase2Strategy);
        boss.setPhase3Strategy(phase3Strategy);
        TextureRegion idleSprite = AssetManager.getInstance().getTextureRegion("boss_idle_down");
        boss.setSprite(idleSprite);
        return boss;
    }

    public static Projectile createPlayerProjectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile = new Projectile(x, y, vx, vy, ProjectileType.ANTIDOTE, damage);
        TextureRegion bulletSprite = AssetManager.getInstance().getTextureRegion("bullet_player");
        if (bulletSprite != null) {
            projectile.setSprite(bulletSprite);
        }
        return projectile;
    }

    public static Projectile createEnemyProjectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile = new Projectile(x, y, vx, vy, ProjectileType.BULLET, damage);
        projectile.setHitbox(20f, 20f);
        TextureRegion bulletSprite = AssetManager.getInstance().getTextureRegion("bullet_enemy");
        if (bulletSprite != null) {
            projectile.setSprite(bulletSprite);
        }
        return projectile;
    }

    public static Projectile createBossProjectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile = new Projectile(x, y, vx, vy, ProjectileType.BULLETBOSS, damage);
        projectile.setHitbox(20f, 16f);
        TextureRegion bulletSprite = AssetManager.getInstance().getTextureRegion("bullet_boss");
        if (bulletSprite != null) {
            projectile.setSprite(bulletSprite);
        }
        return projectile;
    }

    public static Projectile createBoss1Projectile(float x, float y, float vx, float vy, int damage) {
        Projectile projectile = new Projectile(x, y, vx, vy, ProjectileType.BULLETBOSS1, damage);
        projectile.setHitbox(22f, 22f);
        TextureRegion bulletSprite = AssetManager.getInstance().getTextureRegion("bullet_boss1");
        if (bulletSprite != null) {
            projectile.setSprite(bulletSprite);
        }

        return projectile;
    }

    public static Projectile createProjectile(float x, float y, float vx, float vy, ProjectileType type, int damage) {
        return new Projectile(x, y, vx, vy, type, damage);
    }

    public static EXP createExp(float x, float y, int amount) {
        EXP exp = new EXP(x, y, amount);
        TextureRegion expSprite = AssetManager.getInstance().getTextureRegion("EXP");
        if (expSprite != null) {
            exp.setSprite(expSprite);
        }
        return exp;
    }
}
