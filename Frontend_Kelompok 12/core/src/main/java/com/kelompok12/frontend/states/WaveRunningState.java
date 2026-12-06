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
        if (stage.isBossDefeated()) {
            stage.triggerVictory();
            return;
        }
        if (stage.isPlayerDead()) {
            stage.triggerGameOver("HP kamu habis!");
            return;
        }
        if (stage.isTimeUp()) {
            stage.triggerGameOver("Waktu 5 menit habis! Boss belum dikalahkan.");
            return;
        }

        if (stage.tryLevelUp()) {
            stage.changeState(stage.getLevelUpState());
        }
    }
}
