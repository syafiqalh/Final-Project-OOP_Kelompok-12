package com.kelompok12.frontend.objects.entities;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.objects.strategies.BossPhaseStrategy;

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

    public Boss(String name, int hp, float x, float y, Player target, BossPhaseStrategy phaseStrategy) {
        super(x, y, 64f, 64f, Color.RED, name, hp);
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
        if (phaseStrategy != null) {
            phaseStrategy.updateMovement(this, target, delta);
            phaseStrategy.update(this, target, delta);
        }
    }

    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        if (!isAlive()) {
            return;
        }
        if (currentPhase < 3 && getHp() < 122 && phase3Strategy != null) {
            setPhaseStrategy(phase3Strategy);
            setSpeed(75f);
            currentPhase = 3;
        } else if (currentPhase == 1 && getHp() <= 244 && phase2Strategy != null) {
            setPhaseStrategy(phase2Strategy);
            setSpeed(55f);
            currentPhase = 2;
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
