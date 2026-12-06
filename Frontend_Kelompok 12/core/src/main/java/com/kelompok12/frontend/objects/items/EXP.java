package com.kelompok12.frontend.objects.items;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.objects.GameObject;
import com.kelompok12.frontend.objects.entities.Player;

public class EXP extends GameObject {
    private int amount;
    private Player targetPlayer;

    public EXP(float x, float y, int amount) {
        super(x, y, 16, 16, 0, Color.GREEN);
        this.amount = amount;
        clampToArena();
    }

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

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    // tandai supaya XP bergerak ke arah player
    public void attractTo(Player player) {
        this.targetPlayer = player;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (targetPlayer != null && targetPlayer.isActive()) {
            float targetX = targetPlayer.getX() + targetPlayer.getWidth() / 2f;
            float targetY = targetPlayer.getY() + targetPlayer.getHeight() / 2f;
            float dx = targetX - (x + width / 2f);
            float dy = targetY - (y + height / 2f);
            float dist = (float) Math.hypot(dx, dy);

            if (dist > 1f) {
                float pullSpeed = 500f;
                setX(x + (dx / dist) * pullSpeed * delta);
                setY(y + (dy / dist) * pullSpeed * delta);
            }
        }
    }
}
