package com.kelompok12.frontend.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.projectiles.Projectile;
import com.kelompok12.frontend.projectiles.ProjectileType;
import com.kelompok12.frontend.systems.AssetManager;
import com.kelompok12.frontend.systems.ProjectileManager;

public class Player extends GameObject {

    private int hp = 100;
    private int maxHp = hp;
    private int damage = 15;
    private int exp = 0;

    private float lastX = 1f;
    private float lastY = 0f;
    private String currentDir = "down";

    private float shootCooldown = 0.25f;
    private float shootTimer = 0f;

    public Player(float x, float y) {
        super(x, y, 32f, 32f, 200f, Color.BLUE);
        setSpriteSize(52f, 52f); // Proporsi 1:1 presisi dengan tile 360x364
    }

    @Override
    public void update(float delta) {
        if (shootTimer > 0f) {
            shootTimer -= delta;
        }
    }

    public void move(float dx, float dy) {
        if (dx != 0f || dy != 0f) {
            lastX = Math.signum(dx);
            lastY = Math.signum(dy);
            updateDirection(dx, dy);
            updateAnimationState(Gdx.graphics.getDeltaTime(), true);
        } else {
            updateAnimationState(Gdx.graphics.getDeltaTime(), false);
        }

        this.x += dx * this.speed;
        this.y += dy * this.speed;
    }

    private void updateDirection(float dx, float dy) {
        if (Math.abs(dx) >= Math.abs(dy)) {
            currentDir = (dx > 0) ? "right" : "left";
        } else {
            currentDir = (dy > 0) ? "up" : "down";
        }
    }

    public void updateAnimationState(float delta, boolean isMoving) {
        AssetManager assets = AssetManager.getInstance();
        if (isMoving) {
            Animation<TextureRegion> anim = assets.getAnimation("player_" + currentDir);
            if (anim != null) {
                setAnimation(anim);
                stateTime += delta;
            }
        } else {
            setAnimation(null);
            TextureRegion idle = assets.getTextureRegion("player_" + currentDir);
            if (idle != null) {
                setSprite(idle);
            }
            stateTime = 0f;
        }
    }

    public void shoot(ProjectileManager projectileManager, float targetX, float targetY) {
        if (projectileManager == null || shootTimer > 0f) {
            return;
        }

        float centerX = this.x + (this.width / 2f);
        float centerY = this.y + (this.height / 2f);

        float dirX = targetX - centerX;
        float dirY = targetY - centerY;
        float length = (float) Math.hypot(dirX, dirY);

        if (length > 0f) {
            dirX /= length;
            dirY /= length;
        } else {
            dirX = lastX;
            dirY = lastY;
        }

        float bulletSpeed = 400f;
        float vx = dirX * bulletSpeed;
        float vy = dirY * bulletSpeed;

        float spawnX = centerX - 8f;
        float spawnY = centerY - 8f;

        projectileManager.spawnPlayerProjectile(spawnX, spawnY, vx, vy, this.damage);
        shootTimer = shootCooldown;
    }

    public void takeDamage(int damage) {
        this.hp -= damage;
        if (this.hp < 0) {
            this.hp = 0;
        }
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public int getExp() { return exp; }
    public void setExp(int exp) { this.exp = exp; }
    public float getShootCooldown() { return shootCooldown; }
    public void setShootCooldown(float shootCooldown) { this.shootCooldown = Math.max(0.05f, shootCooldown); }
}
