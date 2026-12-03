package com.kelompok12.frontend.projectiles;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.objects.GameObject;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Projectile extends GameObject {
    private ProjectileType projectileType;
    private int damage;
    private float vx, vy;
    private float angle;

    public Projectile(float x, float y, float vx, float vy, ProjectileType projectileType, int damage) {
        //atur ukuran peluru disini
        super(x, y, 16f, 16f, 100f, projectileType == ProjectileType.ANTIDOTE ? Color.YELLOW : Color.MAGENTA);
        this.projectileType = projectileType;
        this.damage = damage;
        this.vx = vx;
        this.vy = vy;
        float calculatedAngle = (float) Math.toDegrees(Math.atan2(vy, vx));
        if (calculatedAngle < 0) calculatedAngle += 360f;
        this.angle = calculatedAngle;
        this.damage = damage;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        this.x += vx * delta;
        this.y += vy * delta;
    }

    @Override
    public void render(SpriteBatch batch) { //untuk merotasi peluru agar gak ke kanan terus
        if (sprite != null) {
            batch.draw(
                sprite,
                x, y,
                width / 2f, height / 2f,
                width, height,
                1f, 1f,
                angle
            );
        }
    }

    public void init(float x, float y, float vx, float vy, ProjectileType projectileType, int damage) {

        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        float calculatedAngle = (float) Math.toDegrees(Math.atan2(vy, vx));
        if (calculatedAngle < 0) calculatedAngle += 360f;
        this.angle = calculatedAngle;
        this.speed = (float) Math.hypot(vx, vy);
        this.projectileType = projectileType;
        this.damage = damage;
        this.color = projectileType == ProjectileType.ANTIDOTE ? Color.YELLOW : Color.MAGENTA;
        this.active = true;
        this.stateTime = 0;
    }

    public void setVelocity(float vx, float vy) {
        this.vx = vx;
        this.vy = vy;
        updateAngle();
    }

    private void updateAngle() {
        float calculatedAngle = (float) Math.toDegrees(Math.atan2(vy, vx));
        if (calculatedAngle < 0) calculatedAngle += 360f;
        this.angle = calculatedAngle;
    }

    public void setDirection(float angleDegrees) {
        this.angle = angleDegrees;
        float rad = (float) Math.toRadians(angleDegrees);
        this.vx = (float) Math.cos(rad) * speed;
        this.vy = (float) Math.sin(rad) * speed;
    }

    public ProjectileType getProjectileType() {
        return projectileType;
    }

    public void setProjectileType(ProjectileType projectileType) {
        this.projectileType = projectileType;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public float getVx() {
        return vx;
    }

    public void setVx(float vx) {
        this.vx = vx;
    }

    public float getVy() {
        return vy;
    }

    public void setVy(float vy) {
        this.vy = vy;
    }

    public void setAngle(float angle) {
        this.angle = angle;
    }

    public float getAngle() {
        return angle;
    }
}
