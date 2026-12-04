package com.kelompok12.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.kelompok12.frontend.systems.StageFacade;

public class PausedState implements GameState {
    private final StageFacade stage;

    public PausedState(StageFacade stage) {
        this.stage = stage;
    }

    @Override
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            stage.changeState(stage.getWaveRunningState());
        }
    }
}
