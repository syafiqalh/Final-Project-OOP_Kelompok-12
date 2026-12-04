package com.kelompok12.frontend.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.kelompok12.frontend.systems.StageFacade;

public class WaveRunningState implements GameState {
    private final StageFacade stage;

    public WaveRunningState(StageFacade stage) {
        this.stage = stage;
    }

    @Override
    public void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            stage.changeState(stage.getPausedState());
            return;
        }

        stage.runSimulation(delta);

        if (stage.tryLevelUp()) {
            stage.changeState(stage.getLevelUpState());
        }
    }
}
