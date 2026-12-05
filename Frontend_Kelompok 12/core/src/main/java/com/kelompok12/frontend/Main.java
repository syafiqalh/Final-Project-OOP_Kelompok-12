package com.kelompok12.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.kelompok12.frontend.MainMenu.MainMenuScreen;
import com.kelompok12.frontend.systems.StageFacade;
import com.kelompok12.frontend.core.GameViewport;

public class Main extends ApplicationAdapter {
    private StageFacade stage;
    private MainMenuScreen mainMenuScreen;
    private boolean inMenu = false;

    @Override
    public void resize(int width, int height) {
        GameViewport.resize(width, height);
    }
    @Override
    public void create() {
        stage = new StageFacade();

        if (inMenu) {
            mainMenuScreen = new MainMenuScreen(this);
        } else {
            Gdx.input.setInputProcessor(null);
        }
        GameViewport.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();d
        stage.update(delta);
        stage.render(delta);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (mainMenuScreen != null) {
            mainMenuScreen.dispose();
        }
    }
}
