package com.kelompok12.frontend.objects.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.kelompok12.frontend.objects.strategies.BossPhaseStrategy;
import com.kelompok12.frontend.systems.AudioManager;
import com.kelompok12.frontend.systems.AssetManager;

public class Boss extends Enemy {
    private Player target;
    private BossPhaseStrategy phaseStrategy;
    private float attackTimer = 0f;
    private float cooldownTimer = 0f;
    private boolean attacking = false;
    private boolean hitRegistered = false;
    private BossPhaseStrategy phase2Strategy;
    private BossPhaseStrategy phase3Strategy;
    private int currentPhase = 1;
    private String currentDir = "down";
    private float auraStateTime = 0f;
    private final float AURA_WIDTH = 86f;
    private final float AURA_HEIGHT = 95f;

    public Boss(String name, int hp, float x, float y, Player target, BossPhaseStrategy phaseStrategy) {
        super(x, y, 40f, 65f, Color.RED, name, hp);
        this.target = target;
        this.speed = 40f;
        this.phaseStrategy = phaseStrategy;
    }

    @Override
    public void update(float delta) {
        if (!isAlive()) {
            return;
        }
        super.update(delta);
        float oldX = getX();
        float oldY = getY();
        if (phaseStrategy != null) {
            phaseStrategy.updateMovement(this, target, delta);
            phaseStrategy.update(this, target, delta);
        }
        float dx = getX() - oldX;
        float dy = getY() - oldY;
        updateAnimationState(dx, dy, delta);
        if (currentPhase == 3) {
            auraStateTime += delta;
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
            Animation<TextureRegion> anim = assets.getAnimation("boss_" + currentDir);

            if (anim != null) {
                setAnimation(anim);
                stateTime += delta;
            }
        } else {
            setAnimation(null);
            TextureRegion idleSprite = assets.getTextureRegion("boss_idle_" + currentDir);
            setSprite(idleSprite);
            stateTime = 0f;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (batch != null && isActive()) {
            if (currentPhase == 3) {
                Animation<TextureRegion> auraAnimation = AssetManager.getInstance().getAnimation("boss_aura");

                if (auraAnimation != null) {
                    TextureRegion auraFrame = auraAnimation.getKeyFrame(auraStateTime);
                    float drawX = x - Math.round((AURA_WIDTH - width) / 2f);
                    float drawY = y - Math.round((spriteHeight - height) / 2f);
                    batch.draw(auraFrame, drawX, drawY, AURA_WIDTH, AURA_HEIGHT);
                }
            }

            super.render(batch);
        }
    }

    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        if (!isAlive()) {
            return;
        }
        if (currentPhase < 3 && getHp() < getMaxHP() * 0.35f && phase3Strategy != null) {
            setPhaseStrategy(phase3Strategy);
            setSpeed(75f);
            currentPhase = 3;
            AudioManager.getInstance().playSfx("boss_phase");
        } else if (currentPhase == 1 && getHp() < getMaxHP() * 0.70f && phase2Strategy != null) {
            setPhaseStrategy(phase2Strategy);
            setSpeed(55f);
            currentPhase = 2;
            AudioManager.getInstance().playSfx("boss_phase");
        }
    }

    public void setPhaseStrategy(BossPhaseStrategy phaseStrategy) {
        if (phaseStrategy != null) {
            this.phaseStrategy = phaseStrategy;
        }
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    public void setAttackTimer(float attackTimer) {
        this.attackTimer = attackTimer;
    }

    public float getCooldownTimer() {
        return cooldownTimer;
    }

    public void setCooldownTimer(float cooldownTimer) {
        this.cooldownTimer = cooldownTimer;
    }

    public boolean isAttacking() {
        return attacking;
    }

    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    public boolean isHitRegistered() {
        return hitRegistered;
    }

    public void setHitRegistered(boolean hitRegistered) {
        this.hitRegistered = hitRegistered;
    }

    public void setPhase2Strategy(BossPhaseStrategy phase2Strategy) {
        this.phase2Strategy = phase2Strategy;
    }

    public void setPhase3Strategy(BossPhaseStrategy phase3Strategy) {
        this.phase3Strategy = phase3Strategy;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }
}
