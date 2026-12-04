package com.kelompok12.frontend.states;

import com.kelompok12.frontend.systems.StageFacade;

/** Arena dijeda sampai pemain memilih 1 dari 3 kartu upgrade. */
public class LevelUpState implements GameState {
    private final StageFacade stage;

    public LevelUpState(StageFacade stage) {
        this.stage = stage;
    }

    @Override
    public void update(float delta) {
        if (stage.applyChosenUpgrade()) {
            stage.changeState(stage.getWaveRunningState());
        }
    }

    @Override
    public void renderOverlay(float screenWidth, float screenHeight) {
        stage.renderUpgradeModal(screenWidth, screenHeight);
    }
}
