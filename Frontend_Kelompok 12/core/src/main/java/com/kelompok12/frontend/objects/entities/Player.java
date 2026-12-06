package com.kelompok12.frontend.objects.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.strategies.ShootingStrategy;
import com.kelompok12.frontend.objects.strategies.SingleShotStrategy;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.AssetManager;
import com.kelompok12.frontend.systems.ProjectileManager;
import com.kelompok12.frontend.upgrades.UpgradeType;

import java.util.ArrayList;
import java.util.List;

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
    private ShootingStrategy shootingStrategy = new SingleShotStrategy();

    private float dashCooldown = 1.5f;
    private float dashCooldownTimer = 0f;
    private float dashDuration = 0.15f;
    private float dashTimer = 0f;
    private float dashSpeedMultiplier = 4f; // 200 * 4 = 800 px/s -> 120 px dalam 0.15s
    private boolean isDashing = false;

    private float vacuumCooldown = 10f;
    private float vacuumCooldownTimer = 0f;

    private List<UpgradeType> unlockedUpgrades = new ArrayList<>();
    private float regenInterval = 2f;
    private float regenTimer = 0f;

    private List<Enemy> rammedEnemies = new ArrayList<>();

    public Player(float x, float y) {
        super(x, y, 32f, 32f, 200f, Color.BLUE);
        setSpriteSize(52f, 52f); // Proporsi 1:1 presisi dengan tile 360x364
        clampToArena();
    }

    @Override
    public void update(float delta) {
        if (shootTimer > 0f) {
            shootTimer -= delta;
        }
        if (dashCooldownTimer > 0f) {
            dashCooldownTimer -= delta;
        }
        if (vacuumCooldownTimer > 0f) {
            vacuumCooldownTimer = Math.max(0f, vacuumCooldownTimer - delta);
        }
        if (isDashing) {
            move(lastX * delta, lastY * delta, dashSpeedMultiplier);
            dashTimer -= delta;
            if (dashTimer <= 0f) {
                isDashing = false;
            }
        }

        if (hasUpgrade(UpgradeType.REGENERATION) && isAlive() && hp < maxHp) {
            regenTimer += delta;
            if (regenTimer >= regenInterval) {
                regenTimer = 0;
                setHp(getHp() + 5);
            }
        } else {
            regenTimer = 0f;
        }
    }

    public void move(float dx, float dy) {
        if (isDashing) {
            return;
        }
        move(dx, dy, 1f);
    }

    private void move(float dx, float dy, float speedMultiplier) {
        if (dx != 0f || dy != 0f) {
            float length = (float) Math.hypot(dx, dy);
            lastX = dx / length;
            lastY = dy / length;
            updateDirection(dx, dy);
            updateAnimationState(Gdx.graphics.getDeltaTime(), true);
        } else {
            updateAnimationState(Gdx.graphics.getDeltaTime(), false);
        }

        this.x += dx * this.speed * speedMultiplier;
        this.y += dy * this.speed * speedMultiplier;
        clampToArena();
    }

    public void dash(float dx, float dy) {
        if (isDashing || dashCooldownTimer > 0f) {
            return;
        }

        if (dx != 0f || dy != 0f) {
            float length = (float) Math.hypot(dx, dy);
            lastX = dx / length;
            lastY = dy / length;
        }

        isDashing = true;
        dashTimer = dashDuration;
        dashCooldownTimer = dashCooldown;
        rammedEnemies.clear();
        AudioManager.getInstance().playSfx("dash");
    }

    public boolean ram(Enemy enemy) {
        if (!isDashing || !hasUpgrade(UpgradeType.RAM_DASH) || enemy == null || rammedEnemies.contains(enemy)) {
            return false;
        }
        rammedEnemies.add(enemy);
        return true;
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

        shootingStrategy.shoot(this, projectileManager, targetX, targetY);
        shootTimer = shootCooldown;
    }

    public void takeDamage(int damage) {
        if (isDashing) {
            return;
        }
        this.hp -= damage;
        if (this.hp < 0) {
            this.hp = 0;
        }
    }

    @Override
    public boolean isActive(){
        return isAlive();
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    public void unlockUpgrade(UpgradeType upgrade) {
        if (upgrade != null && !unlockedUpgrades.contains(upgrade)) {
            unlockedUpgrades.add(upgrade);
        }
    }

    public boolean hasUpgrade(UpgradeType upgrade) {
        return unlockedUpgrades.contains(upgrade);
    }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = Math.max(0, Math.min(hp, maxHp)); }
    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) {
        if (maxHp > 0) {
            this.maxHp = maxHp;
            if (this.hp > this.maxHp) {
                this.hp = this.maxHp;
            }
        }
    }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public float getSpeed() { return speed; }
    public void setSpeed(float speed) {
        if (speed > 0f) {
            this.speed = speed;
        }
    }
    public ShootingStrategy getShootingStrategy() { return shootingStrategy; }
    public void setShootingStrategy(ShootingStrategy shootingStrategy) {
        if (shootingStrategy != null) {
            this.shootingStrategy = shootingStrategy;
        }
    }
    public int getExp() { return exp; }
    public void setExp(int exp) { this.exp = exp; }
    public float getShootCooldown() { return shootCooldown; }
    public void setShootCooldown(float shootCooldown) { this.shootCooldown = Math.max(0.05f, shootCooldown); }
    public boolean isDashing() { return isDashing; }
    public float getDashCooldownTimer() { return dashCooldownTimer; }

    //  EXP vacuum only if unlocked and off cooldown (starts 10s cooldown)
    public boolean triggerVacuum() {
        if (!hasUpgrade(UpgradeType.VACUUM) || vacuumCooldownTimer > 0f) {
            return false;
        }
        vacuumCooldownTimer = vacuumCooldown;
        return true;
    }

    public float getVacuumCooldownTimer() { return vacuumCooldownTimer; }

    @Override
    public void setX(float x) {
        super.setX(x);
        clampToArena();
    }

    @Override
    public void setY(float y) {
        super.setY(y);
        clampToArena();
    }
}
