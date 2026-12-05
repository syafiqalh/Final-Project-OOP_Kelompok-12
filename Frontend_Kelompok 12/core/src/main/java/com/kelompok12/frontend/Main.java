package com.kelompok12.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.kelompok12.frontend.MainMenu.MainMenuScreen;
import com.kelompok12.frontend.core.GameViewport;
import com.kelompok12.frontend.systems.StageFacade;

public class Main extends ApplicationAdapter {
    private StageFacade stage;
    private MainMenuScreen mainMenuScreen;
    private boolean inMenu = true;

    @Override
    public void create() {
        mainMenuScreen = new MainMenuScreen(
            this,
            this::startOrResumeGame,
            () -> System.out.println("TOP 5 LEADERBOARD clicked"),
            () -> Gdx.app.exit()
        );
        Gdx.input.setInputProcessor(mainMenuScreen.getStage());
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void startOrResumeGame() {
        if (stage == null) {
            stage = new StageFacade(this::openMainMenuFromPause);
        } else {
            stage.changeState(stage.getWaveRunningState());
        }
        inMenu = false;
        Gdx.input.setInputProcessor(null);
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void openMainMenuFromPause() {
        inMenu = true;
        Gdx.input.setInputProcessor(mainMenuScreen.getStage());
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void resize(int width, int height) {
        GameViewport.resize(width, height);
        if (mainMenuScreen != null) {
            mainMenuScreen.resize(width, height);
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (inMenu) {
            mainMenuScreen.render(delta);
        } else if (stage != null) {
            stage.update(delta);
            stage.render(delta);
        }
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
        }
        if (mainMenuScreen != null) {
            mainMenuScreen.dispose();
        }
    }
}
