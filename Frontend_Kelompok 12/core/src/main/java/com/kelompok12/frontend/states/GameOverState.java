package com.kelompok12.frontend.states;

import com.badlogic.gdx.graphics.Color;
import com.kelompok12.frontend.systems.StageFacade;

public class GameOverState extends EndGameState {
    private final Runnable onRestart;
    private final Runnable onExitToMenu;
    private String reason = "Kamu kalah!";

    public GameOverState(StageFacade stage, Runnable onRestart, Runnable onExitToMenu) {
        super(stage);
        this.onRestart = onRestart;
        this.onExitToMenu = onExitToMenu;
    }

    public void setReason(String reason) {
        if (reason != null && !reason.isBlank()) {
            this.reason = reason;
        }
    }

    @Override
    protected String getTitle() {
        return "GAME OVER";
    }

    @Override
    protected Color getTitleColor() {
        return Color.SALMON;
    }

    @Override
    protected String getSubtitle() {
        return reason;
    }

    @Override
    protected String getPrimaryButtonLabel() {
        return "RESTART";
    }

    @Override
    protected String getSecondaryButtonLabel() {
        return "MAIN MENU";
    }

    @Override
    protected String getShortcutHint() {
        return "R / ENTER = Restart   |   M = Main Menu";
    }

    @Override
    protected void onPrimaryAction() {
        if (onRestart != null) {
            onRestart.run();
        }
    }

    @Override
    protected void onSecondaryAction() {
        if (onExitToMenu != null) {
            onExitToMenu.run();
        }
    }
}
