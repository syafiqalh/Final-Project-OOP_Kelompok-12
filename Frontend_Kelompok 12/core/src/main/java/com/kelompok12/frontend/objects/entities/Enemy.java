
package com.kelompok12.frontend.objects.entities;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.strategies.EnemyStrategy;

public class Enemy extends GameObject {

    protected String name;
    protected int hp;
    protected int maxHP;
    protected EnemyStrategy enemyStrategy;

    public Enemy(String name, int hp, float x, float y) {
        super(x, y, 32f, 32f, 100f, Color.RED);

        this.name = name;
        this.hp = Math.max(0, hp);
        this.maxHP = this.hp;

        if (this.hp == 0) {
            destroy();
        }
    }

    public Enemy(float x, float y, float width, float height, Color color, String name, int hp) {
        super(x, y, width, height, 100f, color);

        this.name = name;
        this.hp = Math.max(0, hp);
        this.maxHP = this.hp;

        if (this.hp == 0) {
            destroy();
        }
    }

    public void takeDamage(int damage) {
        if (damage <= 0 || !isActive()) {
            return;
        }

        this.hp -= damage;

        if (this.hp <= 0) {
            this.hp = 0;
            destroy();
        }
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        if (speed > 0f) {
            this.speed = speed;
        }
    }

    public boolean isAlive() {
        return hp > 0 && isActive();
    }
}
