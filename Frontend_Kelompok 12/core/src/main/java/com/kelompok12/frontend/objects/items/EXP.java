package com.kelompok12.frontend.objects.items;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.objects.GameObject;

public class EXP extends GameObject {
    private int amount;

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
}
