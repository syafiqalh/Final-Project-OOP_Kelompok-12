package com.kelompok12.frontend.states;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.systems.StageFacade;

public class    VictoryState extends EndGameState {
    private final Runnable onSubmitAndExit;
    private final Runnable onRestart;

    public VictoryState(StageFacade stage, Runnable onSubmitAndExit, Runnable onRestart) {
        super(stage);
        this.onSubmitAndExit = onSubmitAndExit;
        this.onRestart = onRestart;
    }

    @Override
    protected String getTitle() {
        return "VICTORY!";
    }

    @Override
    protected Color getTitleColor() {
        return Color.GOLD;
    }

    @Override
    protected String getSubtitle() {
        int remainingSec = Math.max(0, (int) stage.getTimeRemaining());
        return "Boss berhasil dikalahkan! Sisa waktu: " + remainingSec + " detik.";
    }

    @Override
    protected String getPrimaryButtonLabel() {
        return "SUBMIT & MAIN MENU";
    }

    @Override
    protected String getSecondaryButtonLabel() {
        return "PLAY AGAIN";
    }

    @Override
    protected String getShortcutHint() {
        return "ENTER / R = Submit & Menu   |   M / ESC = Play Again";
    }

    @Override
    protected void onPrimaryAction() {
        if (onSubmitAndExit != null) {
            onSubmitAndExit.run();
        }
    }

    @Override
    protected void onSecondaryAction() {
        if (onRestart != null) {
            onRestart.run();
        }
    }
}
