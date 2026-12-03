package com.kelompok12.frontend.objects.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.objects.strategies.*;
import com.kelompok12.frontend.systems.AssetManager;

public class Buzzer extends Enemy {
    private Player target;
    private String currentDir = "down";

    public Buzzer(String name, int hp, float x, float y, Player target, EnemyStrategy enemyStrategy) {
        super(x, y, 36f, 52f, Color.RED, name, hp);
        setSpriteSize(46f, 53f);
        this.target = target;
        this.speed = 110f;
        this.enemyStrategy = enemyStrategy;
    }

    @Override
    public void update(float delta) {
        if (!isAlive()) {
            return;
        }
        super.update(delta);
        float oldX = getX();
        float oldY = getY();
        boolean wasAttacking = enemyStrategy.isAttacking();
        enemyStrategy.update(this, target, delta);
        if (enemyStrategy.isAttacking()) {
            if (!wasAttacking) {
                float dx = target.getX() + target.getWidth() / 2f - (getX() + getWidth() / 2f);
                float dy = target.getY() + target.getHeight() / 2f - (getY() + getHeight() / 2f);
                updateDirection(dx, dy);
            }
            updateAttackAnimation();
        } else {
            float dx = getX() - oldX;
            float dy = getY() - oldY;
            updateAnimationState(dx, dy, delta);
        }
    }

    private void updateDirection(float dx, float dy) {
        if (dx == 0f && dy == 0f) {
            return;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx > 0f) {
                currentDir = "right";
            } else {
                currentDir = "left";
            }
        } else {
            if (dy > 0f) {
                currentDir = "up";
            } else {
                currentDir = "down";
            }
        }
    }

    public void updateAnimationState(float dx, float dy, float delta) {
        AssetManager assets = AssetManager.getInstance();

        if (dx != 0f || dy != 0f) {
            updateDirection(dx, dy);
            Animation<TextureRegion> anim =
                assets.getAnimation("buzzer_" + currentDir);
            if (anim != null) {
                setAnimation(anim);
                stateTime += delta;
            }
        } else {
            setAnimation(null);
            TextureRegion idleSprite = assets.getTextureRegion("buzzer_" + currentDir);
            setSprite(idleSprite);
            stateTime = 0f;
        }
    }

    private void updateAttackAnimation() {
        AssetManager assets = AssetManager.getInstance();
        Animation<TextureRegion> anim = assets.getAnimation("buzzer_attack_" + currentDir);
        if (anim != null) {
            setAnimation(anim);
            setStateTime(enemyStrategy.getAttackTime());
        }
    }
}
